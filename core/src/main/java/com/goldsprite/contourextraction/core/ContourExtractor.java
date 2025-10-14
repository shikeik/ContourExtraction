package com.goldsprite.contourextraction.core;

import java.util.*;

public class ContourExtractor {

	protected ExtractionMode mode = ExtractionMode.EXTERNAL_ONLY;

	/**
	 * 使用默认模式提取轮廓（只返回顶点）
	 */
	public List<Contour> findContours(int[][] binaryImage) {
		return findContours(binaryImage, this.mode);
	}

	/**
	 * 使用指定模式提取轮廓（只返回顶点）
	 */
	public List<Contour> findContours(int[][] binaryImage, ExtractionMode mode) {
		int height = binaryImage.length;
		int width = binaryImage[0].length;

		int[][] visited = new int[height][width];
		List<Contour> contours = new ArrayList<>();

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (binaryImage[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND) {

					if (mode == ExtractionMode.EXTERNAL_ONLY) {
						Contour externalContour = traceContourVertices(binaryImage, visited, x, y);
						if (externalContour != null && isExternalContour(externalContour, width, height)) {
							contours.add(externalContour);
						}
					} else {
						Contour contour = traceContourVertices(binaryImage, visited, x, y);
						if (contour != null) {
							boolean isExternal = isExternalContour(contour, width, height);
							contour.isExternal = isExternal;
							contours.add(contour);
						}
					}
				}
			}
		}

		return contours;
	}

	/**
	 * 跟踪轮廓并只返回顶点（使用方向变化检测）
	 */
	protected Contour traceContourVertices(int[][] image, int[][] visited, int startX, int startY) {
		List<Point> allPoints = new ArrayList<>();
		List<Point> vertices = new ArrayList<>();

		// 首先获取所有边界点
		Point startPoint = findStartPoint(image, visited, startX, startY);
		if (startPoint == null) return null;

		Point current = startPoint;
		Point previous = null;

		// 第一阶段：收集所有边界点
		do {
			allPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			Point next = findNextBoundaryPoint(image, visited, current, previous);
			if (next == null) break;

			previous = current;
			current = next;

		} while (!current.equals(startPoint) && allPoints.size() < 1000);

		if (allPoints.size() < 3) return null;

		// 第二阶段：从所有点中提取顶点
		vertices = extractVerticesFromPoints(allPoints);

		return new Contour(vertices, true);
	}

	/**
	 * 从边界点中提取顶点（基于方向变化）
	 */
	protected List<Point> extractVerticesFromPoints(List<Point> points) {
		if (points.size() <= 3) {
			return new ArrayList<>(points);
		}

		List<Point> vertices = new ArrayList<>();
		vertices.add(points.get(0)); // 第一个点总是顶点

		for (int i = 1; i < points.size() - 1; i++) {
			Point prev = points.get(i - 1);
			Point curr = points.get(i);
			Point next = points.get(i + 1);

			// 计算方向向量
			int dx1 = curr.x - prev.x;
			int dy1 = curr.y - prev.y;
			int dx2 = next.x - curr.x;
			int dy2 = next.y - curr.y;

			// 如果方向发生变化，则当前点是顶点
			if (dx1 != dx2 || dy1 != dy2) {
				vertices.add(curr);
			}
		}

		vertices.add(points.get(points.size() - 1)); // 最后一个点总是顶点

		return vertices;
	}

	/**
	 * 更精确的顶点提取算法（基于角度变化）
	 */
	protected List<Point> extractVerticesByAngle(List<Point> points, double angleThreshold) {
		if (points.size() <= 3) {
			return new ArrayList<>(points);
		}

		List<Point> vertices = new ArrayList<>();
		vertices.add(points.get(0));

		for (int i = 1; i < points.size() - 1; i++) {
			Point prev = points.get(i - 1);
			Point curr = points.get(i);
			Point next = points.get(i + 1);

			// 计算两个向量的角度
			double angle = calculateAngle(prev, curr, next);

			// 如果角度变化超过阈值，则是顶点
			if (Math.abs(angle - Math.PI) > angleThreshold) {
				vertices.add(curr);
			}
		}

		vertices.add(points.get(points.size() - 1));

		return vertices;
	}

	/**
	 * 计算三点形成的角度
	 */
	protected double calculateAngle(Point a, Point b, Point c) {
		// 向量BA和BC
		double baX = a.x - b.x;
		double baY = a.y - b.y;
		double bcX = c.x - b.x;
		double bcY = c.y - b.y;

		// 点积
		double dotProduct = baX * bcX + baY * bcY;
		// 模长
		double magBA = Math.sqrt(baX * baX + baY * baY);
		double magBC = Math.sqrt(bcX * bcX + bcY * bcY);

		// 计算角度（弧度）
		return Math.acos(dotProduct / (magBA * magBC));
	}

	/**
	 * 判断是否为外部轮廓
	 */
	protected boolean isExternalContour(Contour contour, int imageWidth, int imageHeight) {
		for (Point p : contour.points) {
			if (p.x == 0 || p.y == 0 || p.x == imageWidth - 1 || p.y == imageHeight - 1) {
				return true;
			}
		}
		return false;
	}

	// 原有的辅助方法保持不变
	protected Point findStartPoint(int[][] image, int[][] visited, int x, int y) {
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

	protected boolean hasBackgroundNeighbor(int[][] image, int x, int y) {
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

	protected Point findNextBoundaryPoint(int[][] image, int[][] visited,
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

	public void setMode(ExtractionMode mode) {
		this.mode = mode;
	}

	public ExtractionMode getMode() {
		return this.mode;
	}
}
