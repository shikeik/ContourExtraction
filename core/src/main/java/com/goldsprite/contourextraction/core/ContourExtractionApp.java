package com.goldsprite.contourextraction.core;

import java.util.List;

public class ContourExtractionApp {

	public static void main(String[] args) {
		// 测试所有形状
		testAllShapes();
	}

	private static void testAllShapes() {
		// 定义所有测试形状
		String[] shapeNames = {
			"六角星", "带空洞六角星", "矩形", "圆形",
			"十字形", "三角形", "环形", "字母A", "多个形状", "复杂形状"
		};

		int[][][] shapes = {
			ImageUtils.createHexagonStarImage(),
			ImageUtils.createHexagonStarWithHole(),
			ImageUtils.createRectangleShape(),
			ImageUtils.createCircleShape(),
			ImageUtils.createCrossShape(),
			ImageUtils.createTriangleShape(),
			ImageUtils.createRingShape(),
			ImageUtils.createLetterAShape(),
			ImageUtils.createMultipleShapes(),
			ImageUtils.createComplexShape()
		};

		for (int i = 0; i < shapes.length; i++) {
			System.out.println("\n" + "=".repeat(50));
			System.out.println("测试形状: " + shapeNames[i]);
			System.out.println("=".repeat(50));

			testShape(shapes[i], shapeNames[i]);
		}
	}

	private static void testShape(int[][] binaryImage, String shapeName) {
		ContourExtractor extractor = new ContourExtractor();
		ContourVisualizer visualizer = new ContourVisualizer();

		// 测试外轮廓模式
		System.out.println("--- 外轮廓模式 ---");
		List<Contour> externalContours = extractor.findContours(binaryImage, ExtractionMode.EXTERNAL_ONLY);
		System.out.println("找到轮廓数量: " + externalContours.size());
		printContourInfo(externalContours);

		// 测试全部轮廓模式
		System.out.println("--- 全部轮廓模式 ---");
		List<Contour> allContours = extractor.findContours(binaryImage, ExtractionMode.ALL_CONTOURS);
		System.out.println("找到轮廓数量: " + allContours.size());
		printContourInfo(allContours);

		// 可视化
		System.out.println("--- 可视化 (" + shapeName + ") ---");
		visualizer.visualizeContours(binaryImage, allContours);
	}

	private static void printContourInfo(List<Contour> contours) {
		for (int i = 0; i < contours.size(); i++) {
			Contour contour = contours.get(i);
			String type = contour.isExternal ? "外部轮廓" : "内部轮廓";
			System.out.printf("  轮廓 %d (%s): %d 个点, 面积: %.1f, 边界框: %s%n",
				i, type, contour.size(), contour.area, contour.boundingBox);
		}
	}
}
