package com.goldsprite.contourextraction.core;

import java.util.*;

public class ContourExtractor {

	private ExtractionMode mode = ExtractionMode.EXTERNAL_ONLY; // 默认只提取外轮廓

	/**
	 * 使用默认模式（EXTERNAL_ONLY）提取轮廓
	 */
	public List<Contour> findContours(int[][] binaryImage) {
		return findContours(binaryImage, this.mode);
	}

	/**
	 * 使用指定模式提取轮廓
	 * @param binaryImage 二值图像 (0=背景, 1=前景)
	 * @param mode 提取模式
	 * @return 提取的轮廓列表
	 */
	public List<Contour> findContours(int[][] binaryImage, ExtractionMode mode) {
		int height = binaryImage.length;
		int width = binaryImage[0].length;

		// 创建访问标记数组
		int[][] visited = new int[height][width];
		List<Contour> contours = new ArrayList<>();

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				// 找到未访问的前景像素作为轮廓起点
				if (binaryImage[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND) {

					Contour contour = traceExternalContour(binaryImage, visited, x, y);
					if (contour != null) {
						if (mode == ExtractionMode.EXTERNAL_ONLY) {
							// 只添加外部轮廓（接触图像边界的轮廓）
							if (isTouchingImageBorder(contour, width, height)) {
								contour.isExternal = true;
								contours.add(contour);
							}
						} else {
							// 添加所有轮廓
							boolean isExternal = isTouchingImageBorder(contour, width, height);
							contour.isExternal = isExternal;
							contours.add(contour);
						}
					}
				}
			}
		}

		return contours;
	}

	/**
	 * 判断轮廓是否接触图像边界
	 */
	private boolean isTouchingImageBorder(Contour contour, int imageWidth, int imageHeight) {
		for (Point p : contour.points) {
			if (p.x == 0 || p.y == 0 || p.x == imageWidth - 1 || p.y == imageHeight - 1) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 判断是否为外部轮廓（接触图像边界的轮廓）
	 */
	private boolean isExternalContour(Contour contour) {
		for (Point p : contour.points) {
			// 如果轮廓点接触图像边界，则是外部轮廓
			if (p.x == 0 || p.y == 0 ||
				p.x == contour.boundingBox.maxX || p.y == contour.boundingBox.maxY) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 设置默认提取模式
	 */
	public void setMode(ExtractionMode mode) {
		this.mode = mode;
	}

	/**
	 * 获取当前提取模式
	 */
	public ExtractionMode getMode() {
		return this.mode;
	}

	/**
	 * 提取所有轮廓（外部和内部）
	 */
	private void extractAllContours(int[][] image, int[][] visited,
									int startX, int startY, List<Contour> contours) {
		// 首先提取当前轮廓
		Contour contour = traceExternalContour(image, visited, startX, startY);
		if (contour != null) {
			// 判断是外部轮廓还是内部轮廓
			boolean isExternal = isExternalContour(contour);
			contour.isExternal = isExternal;
			contours.add(contour);

			if (isExternal) {
				// 如果是外部轮廓，在其内部寻找内部轮廓
				findInternalContours(image, visited, contour, contours);
			}
		}
	}

	/**
	 * 在外部轮廓内部寻找内部轮廓
	 */
	private void findInternalContours(int[][] image, int[][] visited,
									  Contour externalContour, List<Contour> contours) {
		// 获取外部轮廓的边界框
		Contour.BoundingBox bbox = externalContour.boundingBox;

		// 在边界框内扫描寻找内部轮廓
		for (int y = bbox.minY + 1; y < bbox.maxY; y++) {
			for (int x = bbox.minX + 1; x < bbox.maxX; x++) {
				if (image[y][x] == ImageConstants.FOREGROUND &&
					visited[y][x] == ImageConstants.BACKGROUND &&
					isInsideContour(externalContour.points, x, y)) {

					// 找到内部轮廓
					Contour internalContour = traceInternalContour(image, visited, x, y);
					if (internalContour != null) {
						internalContour.isExternal = false;
						contours.add(internalContour);
					}
				}
			}
		}
	}

	/**
	 * 跟踪内部轮廓
	 */
	private Contour traceInternalContour(int[][] image, int[][] visited, int startX, int startY) {
		List<Point> contourPoints = new ArrayList<>();
		Point startPoint = new Point(startX, startY);
		Point current = startPoint;
		Point previous = null;

		do {
			contourPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			Point next = findNextBoundaryPoint(image, visited, current, previous);
			if (next == null) {
				break;
			}

			previous = current;
			current = next;

		} while (!current.equals(startPoint) && contourPoints.size() < 10000);

		return contourPoints.size() > 2 ? new Contour(contourPoints, false) : null;
	}

	/**
	 * 跟踪外部轮廓
	 */
	private Contour traceExternalContour(int[][] image, int[][] visited,
										 int startX, int startY) {
		List<Point> contourPoints = new ArrayList<>();

		// 找到轮廓的起始边界点
		Point startPoint = findStartPoint(image, visited, startX, startY);
		if (startPoint == null) return null;

		Point current = startPoint;
		Point previous = null;

		do {
			contourPoints.add(new Point(current.x, current.y));
			visited[current.y][current.x] = ImageConstants.VISITED;

			// 找到下一个边界点
			Point next = findNextBoundaryPoint(image, visited, current, previous);

			if (next == null) {
				break; // 无法找到下一个点，轮廓结束
			}

			previous = current;
			current = next;

		} while (!current.equals(startPoint) && contourPoints.size() < 10000);

		return contourPoints.size() > 2 ? new Contour(contourPoints, true) : null;
	}

	/**
	 * 判断点是否在轮廓内部（射线法）
	 */
	private boolean isInsideContour(List<Point> contour, int x, int y) {
		int crossings = 0;
		int n = contour.size();

		for (int i = 0; i < n; i++) {
			Point p1 = contour.get(i);
			Point p2 = contour.get((i + 1) % n);

			// 检查射线与边的交点
			if (((p1.y <= y && y < p2.y) || (p2.y <= y && y < p1.y)) &&
				(x < (p2.x - p1.x) * (y - p1.y) / (p2.y - p1.y) + p1.x)) {
				crossings++;
			}
		}

		return (crossings % 2) == 1;
	}

	// 原有的 findStartPoint, hasBackgroundNeighbor, findNextBoundaryPoint 方法保持不变
	// ... [这些方法保持不变] ...

	/**
	 * 找到轮廓起始点
	 */
	private Point findStartPoint(int[][] image, int[][] visited, int x, int y) {
		int height = image.length;
		int width = image[0].length;

		for (int i = y; i < height; i++) {
			for (int j = 0; j < width; j++) {
				if ((i == y && j < x) || i > y) continue;

				if (image[i][j] == ImageConstants.FOREGROUND &&
					visited[i][j] == ImageConstants.BACKGROUND) {
					if (hasBackgroundNeighbor(image, j, i)) {
						return new Point(j, i);
					}
				}
			}
		}
		return null;
	}

	/**
	 * 检查点是否有背景邻居
	 */
	private boolean hasBackgroundNeighbor(int[][] image, int x, int y) {
		int height = image.length;
		int width = image[0].length;

		for (int[] dir : ImageConstants.DIRECTIONS_4) {
			int nx = x + dir[0];
			int ny = y + dir[1];

			if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
				if (image[ny][nx] == ImageConstants.BACKGROUND) {
					return true;
				}
			} else {
				// 图像边界也算作背景
				return true;
			}
		}
		return false;
	}

	/**
	 * 找到下一个边界点
	 */
	private Point findNextBoundaryPoint(int[][] image, int[][] visited,
										Point current, Point previous) {
		int startDir = 0;

		if (previous != null) {
			int dx = current.x - previous.x;
			int dy = current.y - previous.y;

			for (int i = 0; i < ImageConstants.DIRECTIONS_8.length; i++) {
				if (ImageConstants.DIRECTIONS_8[i][0] == dx &&
					ImageConstants.DIRECTIONS_8[i][1] == dy) {
					startDir = (i + 6) % ImageConstants.DIRECTIONS_8.length;
					break;
				}
			}
		}

		for (int i = 0; i < ImageConstants.DIRECTIONS_8.length; i++) {
			int dirIndex = (startDir + i) % ImageConstants.DIRECTIONS_8.length;
			int[] dir = ImageConstants.DIRECTIONS_8[dirIndex];

			int nx = current.x + dir[0];
			int ny = current.y + dir[1];

			if (nx >= 0 && nx < image[0].length && ny >= 0 && ny < image.length) {
				if (image[ny][nx] == ImageConstants.FOREGROUND) {
					return new Point(nx, ny);
				}
			}
		}

		return null;
	}

}
