package com.goldsprite.contourextraction.core;

public class ImageConstants {
	// 像素状态常量
	public static final int BACKGROUND = 0;
	public static final int FOREGROUND = 1;
	public static final int VISITED = 2;

	// 8-邻域方向 (用于轮廓跟踪)
	public static final int[][] DIRECTIONS_8 = {
		{1, 0}, {1, -1}, {0, -1}, {-1, -1},  // 右, 右下, 下, 左下
		{-1, 0}, {-1, 1}, {0, 1}, {1, 1}     // 左, 左上, 上, 右上
	};

	// 4-邻域方向
	public static final int[][] DIRECTIONS_4 = {
		{1, 0}, {0, -1}, {-1, 0}, {0, 1}  // 右, 下, 左, 上
	};

	private ImageConstants() {
		// 防止实例化
	}
}
