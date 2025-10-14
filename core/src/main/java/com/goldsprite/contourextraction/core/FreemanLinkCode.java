package com.goldsprite.contourextraction.core;

/**
 * Freeman链码定义
 * 从右上(1)逆时针到右(0)的8方向链码
 */
public class FreemanLinkCode {
	public final int dx;  // x偏移
	public final int dy;  // y偏移
	public final int code; // 链码值

	public FreemanLinkCode(int dx, int dy, int code) {
		this.dx = dx;
		this.dy = dy;
		this.code = code;
	}

	@Override
	public String toString() {
		return "Code-" + code + "(" + dx + "," + dy + ")";
	}
}
