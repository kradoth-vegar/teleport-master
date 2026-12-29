package com.teleportmaster;

import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.game.ChatIconManager;
import net.runelite.client.game.SpriteManager;

/** The skull the game shows above player killers, made small enough to go in a line of text. */
@Singleton
class SkullIcon
{
	private static final int HEIGHT = 13;

	private final SpriteManager spriteManager;
	private final ChatIconManager chatIconManager;

	private boolean requested;
	private int iconId = -1;

	@Inject
	SkullIcon(SpriteManager spriteManager, ChatIconManager chatIconManager)
	{
		this.spriteManager = spriteManager;
		this.chatIconManager = chatIconManager;
	}

	/** Icons can't be removed again, so this does nothing after the first time. */
	void load()
	{
		if (!requested)
		{
			requested = true;
			spriteManager.getSpriteAsync(SpriteID.HEADICONS_PK, 0, sprite -> iconId = chatIconManager.registerChatIcon(shrink(sprite)));
		}
	}

	/** The tag that shows the icon, or an empty string if it is not ready yet. */
	String getTag()
	{
		final int index = chatIconManager.chatIconIndex(iconId);
		return index == -1 ? "" : "<img=" + index + ">";
	}

	/**
	 * Crops the empty edges and scales the rest down. Each new pixel is the average of the ones it covers, and is
	 * either solid or empty, as icons in text can't be see-through.
	 */
	static BufferedImage shrink(BufferedImage image)
	{
		int left = image.getWidth();
		int top = image.getHeight();
		int right = 0;
		int bottom = 0;
		for (int y = 0; y < image.getHeight(); y++)
		{
			for (int x = 0; x < image.getWidth(); x++)
			{
				if (image.getRGB(x, y) >>> 24 != 0)
				{
					left = Math.min(left, x);
					top = Math.min(top, y);
					right = Math.max(right, x + 1);
					bottom = Math.max(bottom, y + 1);
				}
			}
		}
		if (left >= right)
		{
			return image;
		}

		final double scale = Math.max(1, (bottom - top) / (double) HEIGHT);
		final int width = Math.max(1, (int) Math.round((right - left) / scale));
		final int height = Math.max(1, (int) Math.round((bottom - top) / scale));
		final BufferedImage small = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				small.setRGB(x, y, average(image, left + x * scale, top + y * scale, scale, right, bottom));
			}
		}
		return small;
	}

	private static int average(BufferedImage image, double startX, double startY, double size, int right, int bottom)
	{
		double total = 0;
		double solid = 0;
		double red = 0;
		double green = 0;
		double blue = 0;
		for (int y = (int) startY; y < Math.min(bottom, startY + size); y++)
		{
			for (int x = (int) startX; x < Math.min(right, startX + size); x++)
			{
				final double covered = (Math.min(x + 1, startX + size) - Math.max(x, startX))
					* (Math.min(y + 1, startY + size) - Math.max(y, startY));
				final int argb = image.getRGB(x, y);
				total += covered;
				if (argb >>> 24 >= 128)
				{
					solid += covered;
					red += covered * (argb >> 16 & 0xff);
					green += covered * (argb >> 8 & 0xff);
					blue += covered * (argb & 0xff);
				}
			}
		}
		if (solid == 0 || solid < total / 2)
		{
			return 0;
		}
		return 0xff << 24 | (int) (red / solid) << 16 | (int) (green / solid) << 8 | (int) (blue / solid);
	}
}
