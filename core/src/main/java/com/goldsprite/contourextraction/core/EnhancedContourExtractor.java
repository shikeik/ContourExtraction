package com.goldsprite.contourextraction.core;

import java.util.*;

public class EnhancedContourExtractor extends ContourExtractor {

	private ExtractionMode mode = ExtractionMode.EXTERNAL_ONLY;
	private VertexExtractionStrategy vertexStrategy = VertexExtractionStrategy.DIRECTION_CHANGE;
	private double angleThreshold = 0.3; // 弧度

	/**
	 * 使用指定模式和顶点提取策略提取轮廓
	 */
	public List<Contour> findContours(int[][] binaryImage, ExtractionMode mode,
									  VertexExtractionStrategy strategy) {
		this.mode = mode;
		this.vertexStrategy = strategy;
		return findContours(binaryImage);
	}

	public List<Contour> findContours(int[][] binaryImage) {
		int height = binaryImage.length;
		int width = binaryImage[0].length;

		int[][] visited = new int[height][width];
		List<Contour> contours = new ArrayList<>();

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (binaryImage[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND) {

					Contour contour = traceContour(binaryImage, visited, x, y);
					if (contour != null) {
						boolean isExternal = isExternalContour(contour, width, height);

						if (mode == ExtractionMode.EXTERNAL_ONLY && !isExternal) {
							continue;
						}

						contour.isExternal = isExternal;
						contours.add(contour);
					}
				}
			}
		}

		return contours;
	}

	/**
	 * 跟踪轮廓并根据策略提取点
	 */
	private Contour traceContour(int[][] image, int[][] visited, int startX, int startY) {
		List<Point> allPoints = new ArrayList<>();
		List<Point> resultPoints = new ArrayList<>();

		Point startPoint = findStartPoint(image, visited, startX, startY);
		if (startPoint == null) return null;

		Point current = startPoint;
		Point previous = null;

		// 收集所有边界点
		do {
			allPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			Point next = findNextBoundaryPoint(image, visited, current, previous);
			if (next == null) break;

			previous = current;
			current = next;

		} while (!current.equals(startPoint) && allPoints.size() < 1000);

		if (allPoints.size() < 3) return null;

		// 根据策略处理点集
		switch (vertexStrategy) {
			case ALL_POINTS:
				resultPoints = allPoints;
				break;
			case DIRECTION_CHANGE:
				resultPoints = extractVerticesByDirection(allPoints);
				break;
			case ANGLE_THRESHOLD:
				resultPoints = extractVerticesByAngle(allPoints, angleThreshold);
				break;
		}

		return new Contour(resultPoints, true);
	}

	/**
	 * 基于方向变化提取顶点
	 */
	private List<Point> extractVerticesByDirection(List<Point> points) {
		if (points.size() <= 3) return new ArrayList<>(points);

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

			if (dx1 != dx2 || dy1 != dy2) {
				vertices.add(curr);
			}
		}

		vertices.add(points.get(points.size() - 1));
		return vertices;
	}

	// ... 其他方法保持不变 ...

	public void setVertexStrategy(VertexExtractionStrategy strategy) {
		this.vertexStrategy = strategy;
	}

	public void setAngleThreshold(double threshold) {
		this.angleThreshold = threshold;
	}
}
