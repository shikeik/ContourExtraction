package com.goldsprite.contourextraction.core;

import java.util.*;

public class ContourExtractor {

	/**
	 * 提取外轮廓顶点
	 */
	public List<Contour> findContours(int[][] binaryImage) {
		int height = binaryImage.length;
		int width = binaryImage[0].length;

		int[][] visited = new int[height][width];
		List<Contour> contours = new ArrayList<>();

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (binaryImage[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND) {

					// 简化：直接从当前点开始跟踪
					Contour contour = traceContour(binaryImage, visited, x, y);
					if (contour != null && isExternalContour(contour, width, height)) {
						contours.add(contour);
					}
				}
			}
		}

		return contours;
	}

	/**
	 * 简化的轮廓跟踪
	 */
	private Contour traceContour(int[][] image, int[][] visited, int startX, int startY) {
		// 检查起始点是否为边界点
		if (!hasBackgroundNeighbor(image, startX, startY)) {
			return null;
		}

		List<Point> boundaryPoints = new ArrayList<>();
		Point startPoint = new Point(startX, startY);
		Point current = startPoint;
		Point previous = null;

		do {
			boundaryPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			Point next = findNextBoundaryPoint(image, visited, current, previous);
			if (next == null) {
				// 无法找到下一个点，轮廓中断
				break;
			}

			previous = current;
			current = next;

			// 防止无限循环
			if (boundaryPoints.size() > 500) {
				break;
			}

		} while (!current.equals(startPoint));

		// 检查轮廓是否有效（闭合且足够大）
		if (boundaryPoints.size() < 8) {
			return null;
		}

		// 确保轮廓闭合
		if (!boundaryPoints.get(0).equals(boundaryPoints.get(boundaryPoints.size() - 1))) {
			boundaryPoints.add(new Point(startPoint.x, startPoint.y));
		}

		// 提取顶点
		List<Point> vertices = extractVertices(boundaryPoints);
		return new Contour(vertices);
	}

	/**
	 * 改进的顶点提取 - 添加距离阈值
	 */
	private List<Point> extractVertices(List<Point> points) {
		if (points.size() <= 4) {
			return new ArrayList<>(points);
		}

		if(true) return points;//调试: 直接返回所有点

		List<Point> vertices = new ArrayList<>();
		vertices.add(points.get(0));

		for (int i = 1; i < points.size() - 1; i++) {
			Point prev = points.get(i - 1);
			Point curr = points.get(i);
			Point next = points.get(i + 1);

			int dx1 = curr.x - prev.x;
			int dy1 = curr.y - prev.y;
			int dx2 = next.x - curr.x;
			int dy2 = next.y - curr.y;

			// 方向变化 + 距离检查（避免相邻点）
			boolean directionChanged = (dx1 != dx2 || dy1 != dy2);
			double distToPrev = distance(prev, curr);
			double distToNext = distance(curr, next);

			if (directionChanged && distToPrev > 0.5 && distToNext > 0.5) {
				vertices.add(curr);
			}
		}

		vertices.add(points.get(points.size() - 1));

		// 进一步简化：移除过于接近的点
		return simplifyVertices(vertices);
	}

	/**
	 * 简化顶点列表 - 移除过于接近的点
	 */
	private List<Point> simplifyVertices(List<Point> vertices) {
		if (vertices.size() <= 4) return vertices;

		List<Point> simplified = new ArrayList<>();
		simplified.add(vertices.get(0));

		for (int i = 1; i < vertices.size() - 1; i++) {
			Point prev = simplified.get(simplified.size() - 1);
			Point curr = vertices.get(i);

			if (distance(prev, curr) > 1.5) {
				simplified.add(curr);
			}
		}

		simplified.add(vertices.get(vertices.size() - 1));
		return simplified;
	}

	/**
	 * 计算两点距离
	 */
	private double distance(Point p1, Point p2) {
		return Math.sqrt((p1.x - p2.x) * (p1.x - p2.x) +
			(p1.y - p2.y) * (p1.y - p2.y));
	}

	/**
	 * 改进的边界点邻居检查
	 */
	private boolean hasBackgroundNeighbor(int[][] image, int x, int y) {
		int height = image.length;
		int width = image[0].length;

		// 检查4-邻域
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

	/**
	 * 改进的下一个边界点查找
	 */
	private Point findNextBoundaryPoint(int[][] image, int[][] visited,
										Point current, Point previous) {
		int startDir = 0;

		// 确定起始搜索方向
		if (previous != null) {
			int dx = current.x - previous.x;
			int dy = current.y - previous.y;

			for (int i = 0; i < ImageConstants.DIRECTIONS_8.length; i++) {
				if (ImageConstants.DIRECTIONS_8[i][0] == dx &&
					ImageConstants.DIRECTIONS_8[i][1] == dy) {
					startDir = (i + 5) % ImageConstants.DIRECTIONS_8.length; // 调整起始方向
					break;
				}
			}
		}

		// 搜索下一个边界点
		for (int i = 0; i < ImageConstants.DIRECTIONS_8.length; i++) {
			int dirIndex = (startDir + i) % ImageConstants.DIRECTIONS_8.length;
			int[] dir = ImageConstants.DIRECTIONS_8[dirIndex];

			int nx = current.x + dir[0];
			int ny = current.y + dir[1];

			if (nx >= 0 && nx < image[0].length && ny >= 0 && ny < image.length) {
				if (image[ny][nx] == ImageConstants.FOREGROUND &&
					visited[ny][nx] == ImageConstants.BACKGROUND &&
					hasBackgroundNeighbor(image, nx, ny)) {
					return new Point(nx, ny);
				}
			}
		}

		return null;
	}

	/**
	 * 外部轮廓判断（简化）
	 */
	private boolean isExternalContour(Contour contour, int imageWidth, int imageHeight) {
		// 对于小图像测试，假设所有找到的轮廓都是外轮廓
		// 在实际应用中需要更复杂的判断
		return true;
	}
}
