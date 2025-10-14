package com.goldsprite.contourextraction.core;

import java.util.List;

public class ContourExtractionApp {

	public static void main(String[] args) {
		// 创建测试图像（包含内部空洞的六角星）
		int[][] binaryImage = createHexagonStarWithHole();

		System.out.println("=== 只提取外轮廓模式 ===");
		testExtractionMode(binaryImage, ExtractionMode.EXTERNAL_ONLY);

		System.out.println("\n=== 提取全部轮廓模式 ===");
		testExtractionMode(binaryImage, ExtractionMode.ALL_CONTOURS);
	}

	private static void testExtractionMode(int[][] binaryImage, ExtractionMode mode) {
		ContourExtractor extractor = new ContourExtractor();

		long startTime = System.currentTimeMillis();
		List<Contour> contours = extractor.findContours(binaryImage, mode);
		long endTime = System.currentTimeMillis();

		System.out.println("轮廓提取完成，耗时: " + (endTime - startTime) + "ms");
		System.out.println("找到轮廓数量: " + contours.size());

		ContourProcessor processor = new ContourProcessor();
		ContourVisualizer visualizer = new ContourVisualizer();

		for (int i = 0; i < contours.size(); i++) {
			Contour contour = contours.get(i);
			String type = contour.isExternal ? "外部轮廓" : "内部轮廓";
			System.out.printf("轮廓 %d (%s): %d 个点, 面积: %.1f, 边界框: %s%n",
				i, type, contour.size(), contour.area, contour.boundingBox);
		}

		visualizer.visualizeContours(binaryImage, contours);
	}

	/**
	 * 创建带内部空洞的六角星测试图像
	 */
	private static int[][] createHexagonStarWithHole() {
		return new int[][]{
			{0, 0, 0, 0, 1, 0, 0, 0, 0},
			{0, 1, 0, 1, 1, 1, 0, 1, 0},
			{0, 0, 1, 1, 0, 1, 1, 0, 0},
			{0, 1, 1, 0, 0, 0, 1, 1, 0},
			{1, 1, 0, 0, 0, 0, 0, 1, 1},
			{0, 1, 1, 0, 0, 0, 1, 1, 0},
			{0, 0, 1, 1, 0, 1, 1, 0, 0},
			{0, 1, 0, 1, 1, 1, 0, 1, 0},
			{0, 0, 0, 0, 1, 0, 0, 0, 0}
		};
	}
}
