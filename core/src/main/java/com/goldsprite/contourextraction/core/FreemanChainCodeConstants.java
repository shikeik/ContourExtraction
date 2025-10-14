package com.goldsprite.contourextraction.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Freeman链码常量定义
 */
public class FreemanChainCodeConstants {
	// Freeman链码定义：从右上(1)逆时针到右(0)
	public static final List<FreemanLinkCode> LINK_CODES = new ArrayList<>();

	static {
		// 初始化8方向链码 (dx, dy, code)
		LINK_CODES.add(new FreemanLinkCode(1, 1, 1));   // 右上
		LINK_CODES.add(new FreemanLinkCode(0, 1, 2));   // 上
		LINK_CODES.add(new FreemanLinkCode(-1, 1, 3));  // 左上
		LINK_CODES.add(new FreemanLinkCode(-1, 0, 4));   // 左
		LINK_CODES.add(new FreemanLinkCode(-1, -1, 5));   // 左下
		LINK_CODES.add(new FreemanLinkCode(0, -1, 6));    // 下
		LINK_CODES.add(new FreemanLinkCode(1, -1, 7));    // 右下
		LINK_CODES.add(new FreemanLinkCode(1, 0, 0));    // 右
	}

	private FreemanChainCodeConstants() {
		// 防止实例化
	}
}
