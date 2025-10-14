package com.goldsprite.contourextraction.core;

import java.util.List;

public class ContourExtractionApp {

	public static void main(String[] args) {
		// 测试六角星
		testShape(ImageUtils.createHexagonStarImage(), "六角星");

		// 测试空洞六角星
		testShape(ImageUtils.createHexagonStarWithHole(), "空洞六角星");

		// 测试矩形
		testShape(ImageUtils.createRectangleImage(), "矩形");
	}

	private static void testShape(int[][] binaryImage, String shapeName) {
		System.out.println("\n=== 测试形状: " + shapeName + " ===");

		ContourExtractor extractor = new ContourExtractor();
		List<Contour> contours = extractor.findContours(binaryImage);

		System.out.println("找到轮廓数量: " + contours.size());

		for (int i = 0; i < contours.size(); i++) {
			Contour contour = contours.get(i);
			System.out.println("轮廓 " + i + ": " + contour.size() + " 个顶点");

			// 打印所有顶点
			System.out.print("顶点坐标: ");
			for (Point p : contour.points) {
				System.out.print(p + " ");
			}
			System.out.println();
		}
	}
}
