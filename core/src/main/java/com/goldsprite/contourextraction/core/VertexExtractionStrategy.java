package com.goldsprite.contourextraction.core;

public enum VertexExtractionStrategy {
	/**
	 * 基于方向变化提取顶点
	 */
	DIRECTION_CHANGE,

	/**
	 * 基于角度变化提取顶点
	 */
	ANGLE_THRESHOLD,

	/**
	 * 返回所有边界点（原始行为）
	 */
	ALL_POINTS
}
