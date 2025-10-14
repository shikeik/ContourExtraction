package com.goldsprite.contourextraction.core;

import java.util.List;

public class ContourExtractionApp {

	public static void main(String[] args) {
		// 测试简单形状（用于验证链码）
		testShape(ImageUtils.createLShapeImage(), "L形");
		testShape(ImageUtils.createTriangleImage(), "三角形");

//		// 测试矩形
//		testShape(ImageUtils.createRectangleImage(), "矩形");
//
//		// 测试圆角矩形
//		testShape(ImageUtils.createRoundRectangleImage(), "圆角矩形");
//
//		// 测试六角星
//		testShape(ImageUtils.createHexagonStarImage(), "六角星");
//
//		// 测试空洞六角星
//		testShape(ImageUtils.createHexagonStarWithHole(), "空洞六角星");
	}

	private static void testShape(int[][] binaryImage, String shapeName) {
		System.out.println("\n" + "=".repeat(50));
		System.out.println("测试形状: " + shapeName);
		System.out.println("=".repeat(50));

		ContourExtractor extractor = new ContourExtractor();
		List<Contour> contours = extractor.findContours(binaryImage);

		System.out.println("找到轮廓数量: " + contours.size());

		for (int i = 0; i < contours.size(); i++) {
			Contour contour = contours.get(i);
			System.out.println("轮廓 " + i + ": " + contour.size() + " 个顶点");

			// 打印所有顶点
			System.out.print("顶点坐标: ");
			for (int j = 0; j < contour.points.size(); j++) {
				Point p = contour.points.get(j);
				System.out.print(p);
				if (j < contour.points.size() - 1) {
					System.out.print(" → ");
				}
			}
			System.out.println();
		}

		// 使用可视化器
		ContourVisualizer visualizer = new ContourVisualizer();

		System.out.println("\n--- 可视化 ---");
		visualizer.visualizeContours(binaryImage, contours);
	}
}
