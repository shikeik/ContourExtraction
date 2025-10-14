package com.goldsprite.contourextraction.core;

import java.util.List;

public class Contour {
	public List<Point> points;
	public boolean isExternal;
	public double area;
	public BoundingBox boundingBox;

	public Contour(List<Point> points, boolean isExternal) {
		this.points = points;
		this.isExternal = isExternal;
		this.area = calculateArea();
		this.boundingBox = calculateBoundingBox();
	}

	public int size() {
		return points.size();
	}

	private double calculateArea() {
		if (points.size() < 3) return 0;
		double area = 0;
		for (int i = 0; i < points.size(); i++) {
			Point current = points.get(i);
			Point next = points.get((i + 1) % points.size());
			area += current.x * next.y - next.x * current.y;
		}
		return Math.abs(area) / 2.0;
	}

	private BoundingBox calculateBoundingBox() {
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

		for (Point p : points) {
			if (p.x < minX) minX = p.x;
			if (p.y < minY) minY = p.y;
			if (p.x > maxX) maxX = p.x;
			if (p.y > maxY) maxY = p.y;
		}

		return new BoundingBox(minX, minY, maxX, maxY);
	}

	/**
	 * 边界框内部类
	 */
	public static class BoundingBox {
		public final int minX, minY, maxX, maxY;
		public final int width, height;

		public BoundingBox(int minX, int minY, int maxX, int maxY) {
			this.minX = minX;
			this.minY = minY;
			this.maxX = maxX;
			this.maxY = maxY;
			this.width = maxX - minX + 1;
			this.height = maxY - minY + 1;
		}

		@Override
		public String toString() {
			return String.format("[(%d,%d) to (%d,%d)]", minX, minY, maxX, maxY);
		}
	}
}
