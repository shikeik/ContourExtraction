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

					Contour contour = traceContourVertices(binaryImage, visited, x, y);
					if (contour != null && isExternalContour(contour, width, height)) {
						contours.add(contour);
					}
				}
			}
		}

		return contours;
	}

	/**
	 * 跟踪轮廓并提取顶点
	 */
	private Contour traceContourVertices(int[][] image, int[][] visited, int startX, int startY) {
		List<Point> allPoints = new ArrayList<>();
		List<Point> vertices = new ArrayList<>();

		// 获取所有边界点
		Point startPoint = findStartPoint(image, visited, startX, startY);
		if (startPoint == null) return null;

		Point current = startPoint;
		Point previous = null;

		// 收集边界点
		do {
			allPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			Point next = findNextBoundaryPoint(image, visited, current, previous);
			if (next == null) break;

			previous = current;
			current = next;

		} while (!current.equals(startPoint) && allPoints.size() < 1000);

		if (allPoints.size() < 3) return null;

		// 提取顶点（基于方向变化）
		vertices = extractVertices(allPoints);
		return new Contour(vertices);
	}

	/**
	 * 基于方向变化提取顶点
	 */
	private List<Point> extractVertices(List<Point> points) {
		if (points.size() <= 3) {
			return new ArrayList<>(points);
		}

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

			// 方向变化时认为是顶点
			if (dx1 != dx2 || dy1 != dy2) {
				vertices.add(curr);
			}
		}

		vertices.add(points.get(points.size() - 1));
		return vertices;
	}

	/**
	 * 判断是否为外部轮廓
	 */
	private boolean isExternalContour(Contour contour, int imageWidth, int imageHeight) {
		for (Point p : contour.points) {
			if (p.x == 0 || p.y == 0 || p.x == imageWidth - 1 || p.y == imageHeight - 1) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 找到轮廓起始点
	 */
	private Point findStartPoint(int[][] image, int[][] visited, int x, int y) {
		int height = image.length;
		int width = image[0].length;

		for (int i = y; i < height; i++) {
			for (int j = 0; j < width; j++) {
				if ((i == y && j < x) || i > y) continue;

				if (image[i][j] == ImageConstants.FOREGROUND &&
					visited[i][j] == ImageConstants.BACKGROUND) {
					if (hasBackgroundNeighbor(image, j, i)) {
						return new Point(j, i);
					}
				}
			}
		}
		return null;
	}

	/**
	 * 检查是否有背景邻居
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
				return true;
			}
		}
		return false;
	}

	/**
	 * 找到下一个边界点
	 */
	private Point findNextBoundaryPoint(int[][] image, int[][] visited,
										Point current, Point previous) {
		int startDir = 0;

		if (previous != null) {
			int dx = current.x - previous.x;
			int dy = current.y - previous.y;

			for (int i = 0; i < ImageConstants.DIRECTIONS_8.length; i++) {
				if (ImageConstants.DIRECTIONS_8[i][0] == dx &&
					ImageConstants.DIRECTIONS_8[i][1] == dy) {
					startDir = (i + 6) % ImageConstants.DIRECTIONS_8.length;
					break;
				}
			}
		}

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
