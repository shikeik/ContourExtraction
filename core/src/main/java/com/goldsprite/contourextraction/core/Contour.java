package com.goldsprite.contourextraction.core;

import java.util.ArrayList;
import java.util.List;

public class Contour {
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
