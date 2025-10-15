package com.goldsprite.contourextraction.core;

import java.util.List;

public class ContourTracerApp {

	// 测试方法
	public static void main(String[] args) {
		ContourTracer tracer = new ContourTracer();

		// 测试数据
		int[][] testGrid = ImageUtils.createRoundRectangleImage();

		List<ContourTracer.Contour> contours = tracer.traceContours(testGrid);

		System.out.println("找到 " + contours.size() + " 个轮廓");
		for (int i = 0; i < contours.size(); i++) {
			ContourTracer.Contour contour = contours.get(i);
			System.out.println("轮廓 " + i + " 起始点: (" + contour.startX + ", " + contour.startY + ")");
			System.out.println("链码: " + contour.chainCodes);
			System.out.println("顶点可视化: ");
			new ContourVisualizer().visualizeContours(testGrid, contours.get(0));
		}
	}

}
