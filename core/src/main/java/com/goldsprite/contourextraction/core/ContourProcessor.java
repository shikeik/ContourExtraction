package com.goldsprite.contourextraction.core;

import java.util.*;

public class ContourProcessor {

	/**
	 * 轮廓简化 (Douglas-Peucker 算法)
	 */
	public List<Point> simplifyContour(List<Point> contour, double epsilon) {
		if (contour.size() <= 2) return new ArrayList<>(contour);

		// 找到离首尾连线最远的点
		double maxDistance = 0;
		int index = 0;
		Point first = contour.get(0);
		Point last = contour.get(contour.size() - 1);

		for (int i = 1; i < contour.size() - 1; i++) {
			double distance = pointToLineDistance(contour.get(i), first, last);
			if (distance > maxDistance) {
				maxDistance = distance;
				index = i;
			}
		}

		// 如果最大距离大于阈值，递归简化
		if (maxDistance > epsilon) {
			List<Point> result1 = simplifyContour(contour.subList(0, index + 1), epsilon);
			List<Point> result2 = simplifyContour(contour.subList(index, contour.size()), epsilon);

			List<Point> result = new ArrayList<>(result1);
			result.addAll(result2.subList(1, result2.size())); // 避免重复点
			return result;
		} else {
			return Arrays.asList(first, last);
		}
	}

	/**
	 * 计算点到直线的距离
	 */
	private double pointToLineDistance(Point p, Point lineStart, Point lineEnd) {
		double numerator = Math.abs(
			(lineEnd.y - lineStart.y) * p.x -
				(lineEnd.x - lineStart.x) * p.y +
				lineEnd.x * lineStart.y - lineEnd.y * lineStart.x
		);
		double denominator = Math.sqrt(
			Math.pow(lineEnd.y - lineStart.y, 2) +
				Math.pow(lineEnd.x - lineStart.x, 2)
		);
		return numerator / denominator;
	}

	/**
	 * 计算轮廓面积 (鞋带公式)
	 */
	public double calculateArea(List<Point> contour) {
		if (contour.size() < 3) return 0;

		double area = 0;
		for (int i = 0; i < contour.size(); i++) {
			Point current = contour.get(i);
			Point next = contour.get((i + 1) % contour.size());
			area += current.x * next.y - next.x * current.y;
		}
		return Math.abs(area) / 2.0;
	}
}
