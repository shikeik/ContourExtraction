package com.goldsprite.contourextraction.core;

import java.util.*;

public class ContourExtractor {

	/**
	 * 使用Freeman链码提取外轮廓顶点
	 */
	public List<Contour> findContours(int[][] binaryImage) {
		int height = binaryImage.length;
		int width = binaryImage[0].length;

		int[][] visited = new int[height][width];
		List<Contour> contours = new ArrayList<>();

		// 从最底层(y=0)开始，从左到右找第一个前景点作为起点
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (binaryImage[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND) {

					Point startPoint = findStartPoint(binaryImage, visited, x, y);
					if (startPoint != null) {
						Contour contour = traceContourWithChainCode(binaryImage, visited, startPoint);
						if (contour != null && contour.size() >= 3) {
							contours.add(contour);
						}
					}
				}
			}
		}

		return contours;
	}

	/**
	 * 查找有效的轮廓起点（左下前景点）
	 */
	private Point findStartPoint(int[][] image, int[][] visited, int startX, int startY) {
		int height = image.length;
		int width = image[0].length;

		// 从当前点开始寻找有效的边界起点
		for (int y = startY; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if ((y == startY && x < startX) || y > startY) continue;

				if (image[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND &&
					isBoundaryPoint(image, x, y)) {
					return new Point(x, y);
				}
			}
		}
		return null;
	}

	/**
	 * 使用Freeman链码跟踪轮廓
	 */
	private Contour traceContourWithChainCode(int[][] image, int[][] visited, Point startPoint) {
		int height = image.length;
		int width = image[0].length;

		List<Integer> chainCodes = new ArrayList<>();
		List<Point> boundaryPoints = new ArrayList<>();

		Point current = startPoint;
		Point firstPoint = startPoint;
		boolean foundContour = false;

		// 开始轮廓跟踪
		do {
			boundaryPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			// 查找下一个边界点并记录链码
			Point next = findNextByChainCode(image, visited, current);
			if (next == null) {
				break; // 无法继续跟踪
			}

			// 计算链码
			int chainCode = calculateChainCode(current, next);
			chainCodes.add(chainCode);

			current = next;
			foundContour = true;

			// 防止无限循环
			if (boundaryPoints.size() > width * height) {
				break;
			}

		} while (!current.equals(firstPoint));

		if (!foundContour || boundaryPoints.size() < 3) {
			return null;
		}

		// 确保轮廓闭合
		if (!boundaryPoints.get(0).equals(boundaryPoints.get(boundaryPoints.size() - 1))) {
			boundaryPoints.add(new Point(firstPoint.x, firstPoint.y));
		}

		System.out.println("链码序列: " + chainCodes);

		// 提取顶点（根据链码方向变化）
		List<Point> vertices = extractVerticesFromChainCodes(boundaryPoints, chainCodes);
		return new Contour(vertices);
	}

	/**
	 * 使用链码查找下一个边界点
	 */
	private Point findNextByChainCode(int[][] image, int[][] visited, Point current) {
		// 按链码顺序检查8个方向
		for (FreemanLinkCode linkCode : FreemanChainCodeConstants.LINK_CODES) {
			int nx = current.x + linkCode.dx;
			int ny = current.y + linkCode.dy;

			// 检查边界
			if (nx < 0 || nx >= image[0].length || ny < 0 || ny >= image.length) {
				continue;
			}

			// 检查是否为未访问的前景边界点
			if (image[ny][nx] == ImageConstants.FOREGROUND &&
				visited[ny][nx] == ImageConstants.BACKGROUND &&
				isBoundaryPoint(image, nx, ny)) {
				return new Point(nx, ny);
			}
		}
		return null;
	}

	/**
	 * 计算两点之间的链码
	 */
	private int calculateChainCode(Point from, Point to) {
		int dx = to.x - from.x;
		int dy = to.y - from.y;

		for (FreemanLinkCode linkCode : FreemanChainCodeConstants.LINK_CODES) {
			if (linkCode.dx == dx && linkCode.dy == dy) {
				return linkCode.code;
			}
		}
		return -1; // 无效链码
	}

	/**
	 * 根据链码方向变化提取顶点
	 */
	private List<Point> extractVerticesFromChainCodes(List<Point> points, List<Integer> chainCodes) {
		if (points.size() <= 3) {
			return new ArrayList<>(points);
		}

		List<Point> vertices = new ArrayList<>();
		vertices.add(points.get(0)); // 起点总是顶点

		// 分析链码方向变化来提取顶点
		for (int i = 1; i < chainCodes.size(); i++) {
			int prevCode = chainCodes.get(i - 1);
			int currCode = chainCodes.get(i);

			// 如果方向发生变化，则当前点是顶点
			if (prevCode != currCode) {
				vertices.add(points.get(i));
			}
		}

		// 确保包含终点
		if (!vertices.contains(points.get(points.size() - 1))) {
			vertices.add(points.get(points.size() - 1));
		}

		return vertices;
	}

	/**
	 * 判断点是否为边界点
	 */
	private boolean isBoundaryPoint(int[][] image, int x, int y) {
		int height = image.length;
		int width = image[0].length;

		// 检查4-邻域是否有背景
		for (int[] dir : ImageConstants.DIRECTIONS_4) {
			int nx = x + dir[0];
			int ny = y + dir[1];

			if (nx < 0 || nx >= width || ny < 0 || ny >= height) {
				return true; // 图像边界
			}
			if (image[ny][nx] == ImageConstants.BACKGROUND) {
				return true;
			}
		}
		return false;
	}
}
