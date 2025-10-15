package com.goldsprite.contourextraction.core;

import java.util.*;

public class ContourTracer {
	private int[][] grid;
	private boolean[][] visited;
	private int width, height;

	// 方向编码：0-7，从右开始逆时针
	private static final int[][] DIRECTIONS = {
		{1, 0},   // 0: 右
		{1, 1},  // 1: 右上
		{0, 1},  // 2: 上
		{-1, 1}, // 3: 左上
		{-1, 0},  // 4: 左
		{-1, -1},  // 5: 左下
		{0, -1},   // 6: 下
		{1, -1}    // 7: 右下
	};
	private int searchMode = 1;

	public static class Contour {
		public int startX, startY;
		public List<Integer> chainCodes;
		public List<int[]> points;

		public Contour(int startX, int startY) {
			this.startX = startX;
			this.startY = startY;
			this.chainCodes = new ArrayList<>();
			this.points = new ArrayList<>();
		}
	}

	public List<Contour> traceContours(int[][] inputGrid) {
		this.grid = binarize(inputGrid);
		this.height = grid.length;
		this.width = grid[0].length;
		this.visited = new boolean[height][width];

		List<Contour> contours = new ArrayList<>();

		// 从左下到右上扫描寻找轮廓起点
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (grid[y][x] == 1 && !visited[y][x]) {
					Contour contour = traceSingleContour(x, y);
					if (contour != null) {
						contours.add(contour);
						return contours;
					}
				}
			}
		}

		return contours;
	}

	private int[][] binarize(int[][] input) {
		int h = input.length;
		int w = input[0].length;
		int[][] result = new int[h][w];

		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				boolean hasValue = input[y][x] > 0;
				boolean isBorder = isBoundaryPoint(input, x, y);
				result[y][x] = hasValue/* && isBorder*/ ? 1 : 0;
			}
		}
		return result;
	}

	private boolean isBoundaryPoint(int[][] image, int x, int y) {
		if (image[y][x] != ImageConstants.FOREGROUND) return false;

		int height = image.length;
		int width = image[0].length;

		// 检查4-邻域是否有背景
		for (int[] dir : ImageConstants.DIRECTIONS_4) {
			int nx = x + dir[0];
			int ny = y + dir[1];

			if (nx < 0 || nx >= width || ny < 0 || ny >= height) {
				return true; // 图像边界
			}
			if (image[ny][nx] == ImageConstants.BACKGROUND) {
				return true; // 空值边界
			}
		}
		return false;
	}

	private Contour traceSingleContour(int startX, int startY) {
		Contour contour = new Contour(startX, startY);
		searchMode = 1;
		int chainX = startX;
		int chainY = startY;
		int lastDirection = 0; // 初始方向为右

		// 添加起始点作为第一个顶点
		contour.points.add(new int[]{startX, startY});

		do {
			List<Integer> nextDirections = findNextDirection(chainX, chainY, lastDirection);
			if (nextDirections.isEmpty()) {
//				if(searchMode == 1){// 正向查找未找到下一个点, 说明是非封闭轮廓
//					searchMode = -1;
//					chainX = startX;
//					chainY = startY;
//					lastDirection = 4; //初始方向为左
//					continue;
//				}
//				else break;//反向找完, 结束
			}
			int chainCode = nextDirections.get(0);

			chainX = chainX + DIRECTIONS[chainCode][0];
			chainY = chainY + DIRECTIONS[chainCode][1];
			if(searchMode == 1){
				contour.chainCodes.add(chainCode);
				contour.points.add(new int[]{chainX, chainY});
			}
			else{
				contour.startX = chainX;
				contour.startY = chainY;
				int reverseChainCode = (chainCode + 4) % 8;
				contour.chainCodes.add(0, reverseChainCode);
				contour.points.add(0, new int[]{chainX, chainY});
			}

			// 移动到下一个点
			lastDirection = chainCode;

			// 标记为已访问
			if (chainY >= 0 && chainY < height && chainX >= 0 && chainX < width) {
				visited[chainY][chainX] = true;
			}

		} while (!(chainX == startX && chainY == startY && searchMode == 1));

//        // 确保轮廓闭合
//        if (contour.chainCodes.size() > 0) {
//            contour.vertices.add(new int[]{startX, startY});
//        }

		return contour.chainCodes.size() > 0 ? contour : null;
	}

	private List<Integer> findNextDirection(int x, int y, int lastDirection) {
		// 搜索起点：从上次方向的最右边开始：开始方向为右，转换后为左下
		int startSearch = searchMode == 1 ? (lastDirection + 5) % 8 : (lastDirection+3)%8;
		List<Integer> directions = new ArrayList<>();

		// 逆时针搜索8个方向
		for (int i = 0;i < 8; i ++) {
			int direction = Math.abs(startSearch + i * (searchMode == 1?1:-1)) % 8;
			int nextX = x + DIRECTIONS[direction][0];
			int nextY = y + DIRECTIONS[direction][1];

			// 检查边界
			if (nextY >= 0 && nextY < height && nextX >= 0 && nextX < width) {
				if (grid[nextY][nextX] == 1/* && !visited[nextY][nextX]*/) {
					directions.add(direction);
					if(directions.size() >= 2) break;
				}
			}
		}
		return directions; // 未找到相邻前景点
	}
}
