package com.goldsprite.contourextraction.core;

import java.util.List;

public class ContourExtractionApp {

	public static void main(String[] args) {
		// 创建测试图像
//		int[][] binaryImage = ImageUtils.createDynamicHexagonImage(80, 80);
		int[][] binaryImage = ImageUtils.createHexagonStarImage();

		System.out.println("开始轮廓提取...");
		long startTime = System.currentTimeMillis();

		// 提取轮廓
		ContourExtractor extractor = new ContourExtractor();
		List<Contour> contours = extractor.findContours(binaryImage);

		long endTime = System.currentTimeMillis();
		System.out.println("轮廓提取完成，耗时: " + (endTime - startTime) + "ms");
		System.out.println("找到轮廓数量: " + contours.size());

		// 处理每个轮廓
		ContourProcessor processor = new ContourProcessor();
		for (int i = 0; i < contours.size(); i++) {
			Contour contour = contours.get(i);
			System.out.println("轮廓 " + i + ": " +
				contour.size() + " 个点, " +
				"面积: " + processor.calculateArea(contour.points));

			// 简化轮廓
			List<Point> simplified = processor.simplifyContour(contour.points, 2.0);
			System.out.println("简化后: " + simplified.size() + " 个点");

			// 输出前10个点
			System.out.println("前10个点:");
			for (int j = 0; j < Math.min(10, simplified.size()); j++) {
				System.out.println("  " + simplified.get(j));
			}
			System.out.println();
		}

		// 可视化
		ContourVisualizer visualizer = new ContourVisualizer();
		visualizer.visualizeContours(binaryImage, contours);
	}
}
