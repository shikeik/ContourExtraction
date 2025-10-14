package com.goldsprite.contourextraction.core;

import java.util.*;

public class ContourExtractor {

	/**
	 * Suzuki85 风格的轮廓提取算法
	 * @param binaryImage 二值图像 (0=背景, 1=前景)
	 * @return 提取的轮廓列表
	 */
	public List<Contour> findContours(int[][] binaryImage) {
		int height = binaryImage.length;
		int width = binaryImage[0].length;

		// 创建访问标记数组
		int[][] visited = new int[height][width];
		List<Contour> contours = new ArrayList<>();

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				// 找到未访问的前景像素作为轮廓起点
				if (binaryImage[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND) {
					// 提取外部轮廓
					Contour externalContour = traceExternalContour(binaryImage, visited, x, y);
					if (externalContour != null) {
						contours.add(externalContour);
					}
				}
			}
		}

		return contours;
	}

	/**
	 * 跟踪外部轮廓
	 */
	private Contour traceExternalContour(int[][] image, int[][] visited,
										 int startX, int startY) {
		List<Point> contourPoints = new ArrayList<>();

		// 找到轮廓的起始边界点
		Point startPoint = findStartPoint(image, visited, startX, startY);
		if (startPoint == null) return null;

		Point current = startPoint;
		Point previous = null;

		do {
			contourPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			// 找到下一个边界点
			Point next = findNextBoundaryPoint(image, visited, current, previous);

			if (next == null) {
				break; // 无法找到下一个点，轮廓结束
			}

			previous = current;
			current = next;

		} while (!current.equals(startPoint) && contourPoints.size() < 10000); // 防止无限循环

		return new Contour(contourPoints, true);
	}

	/**
	 * 找到轮廓起始点
	 */
	private Point findStartPoint(int[][] image, int[][] visited, int x, int y) {
		int height = image.length;
		int width = image[0].length;

		// 从当前点开始向左上扫描，找到最左上角的前景点
		for (int i = y; i < height; i++) {
			for (int j = 0; j < width; j++) {
				if ((i == y && j < x) || i > y) continue;

				if (image[i][j] == ImageConstants.FOREGROUND &&
					visited[i][j] == ImageConstants.BACKGROUND) {
					// 检查是否是边界点（至少有一个背景邻居）
					if (hasBackgroundNeighbor(image, j, i)) {
						return new Point(j, i);
					}
				}
			}
		}
		return null;
	}

	/**
	 * 检查点是否有背景邻居
	 */
	private boolean hasBackgroundNeighbor(int[][] image, int x, int y) {
		int height = image.length;
		int width = image[0].length;

		for (int[] dir : ImageConstants.DIRECTIONS_4) {
			int nx = x + dir[0];
			int ny = y + dir[1];

			if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
				if (image[ny][nx] == ImageConstants.BACKGROUND) {
					return true;
				}
			} else {
				// 图像边界也算作背景
				return true;
			}
		}
		return false;
	}

	/**
	 * 找到下一个边界点 (使用8-邻域搜索)
	 */
	private Point findNextBoundaryPoint(int[][] image, int[][] visited,
										Point current, Point previous) {
		int startDir = 0;

		// 计算起始搜索方向
		if (previous != null) {
			int dx = current.x - previous.x;
			int dy = current.y - previous.y;

			// 根据移动方向确定起始搜索方向
			for (int i = 0; i < ImageConstants.DIRECTIONS_8.length; i++) {
				if (ImageConstants.DIRECTIONS_8[i][0] == dx &&
					ImageConstants.DIRECTIONS_8[i][1] == dy) {
					startDir = (i + 6) % ImageConstants.DIRECTIONS_8.length; // 从左侧开始搜索
					break;
				}
			}
		}

		// 在8-邻域中搜索下一个边界点
		for (int i = 0; i < ImageConstants.DIRECTIONS_8.length; i++) {
			int dirIndex = (startDir + i) % ImageConstants.DIRECTIONS_8.length;
			int[] dir = ImageConstants.DIRECTIONS_8[dirIndex];

			int nx = current.x + dir[0];
			int ny = current.y + dir[1];

			if (nx >= 0 && nx < image[0].length && ny >= 0 && ny < image.length) {
				if (image[ny][nx] == ImageConstants.FOREGROUND) {
					return new Point(nx, ny);
				}
			}
		}

		return null;
	}
}
