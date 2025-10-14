package com.goldsprite.contourextraction.core;

import java.awt.image.BufferedImage;
import java.util.Random;

public class ImageUtils {

	/**
	 * 从 BufferedImage 创建二值数组
	 */
	public static int[][] imageToBinaryArray(BufferedImage image, int threshold) {
		int width = image.getWidth();
		int height = image.getHeight();
		int[][] binary = new int[height][width];

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int rgb = image.getRGB(x, y);
				int r = (rgb >> 16) & 0xFF;
				int g = (rgb >> 8) & 0xFF;
				int b = rgb & 0xFF;

				// 计算灰度值
				int gray = (r + g + b) / 3;
				binary[y][x] = (gray > threshold) ? ImageConstants.FOREGROUND : ImageConstants.BACKGROUND;
			}
		}
		return binary;
	}

	/**
	 * 创建测试用的六角星图像
	 */
	public static int[][] createHexagonStarImage() {
		return new int[][]{
			{ 0, 0, 0, 0, 1, 0, 0, 0, 0 },
			{ 0, 1, 0, 1, 1, 1, 0, 1, 0 },
			{ 0, 0, 1, 1, 1, 1, 1, 0, 0 },
			{ 0, 1, 1, 1, 1, 1, 1, 1, 0 },
			{ 1, 1, 1, 1, 1, 1, 1, 1, 1 },
			{ 0, 1, 1, 1, 1, 1, 1, 1, 0 },
			{ 0, 0, 1, 1, 1, 1, 1, 0, 0 },
			{ 0, 1, 0, 1, 1, 1, 0, 1, 0 },
			{ 0, 0, 0, 0, 1, 0, 0, 0, 0 },
		};
	}

	/**
	 * 创建动态生成的六角形图像（带噪声）
	 */
	public static int[][] createDynamicHexagonImage(int width, int height) {
		int[][] image = new int[height][width];

		// 创建一个六角形作为测试
		int centerX = width / 2;
		int centerY = height / 2;
		int radius = Math.min(width, height) / 3;

		// 生成六角形
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				// 计算到中心的距离和角度
				double dx = x - centerX;
				double dy = y - centerY;
				double distance = Math.sqrt(dx * dx + dy * dy);
				double angle = Math.atan2(dy, dx);

				// 六角形的边界函数
				double hexRadius = radius * Math.cos(Math.PI / 6) /
					Math.cos(angle % (Math.PI / 3) - Math.PI / 6);

				image[y][x] = (distance <= hexRadius) ? ImageConstants.FOREGROUND : ImageConstants.BACKGROUND;
			}
		}

		// 添加一些噪声点
		Random random = new Random(42);
		for (int i = 0; i < 50; i++) {
			int x = random.nextInt(width);
			int y = random.nextInt(height);
			image[y][x] = ImageConstants.FOREGROUND;
		}

		return image;
	}
}
