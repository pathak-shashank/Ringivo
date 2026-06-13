import struct

def get_bbox(filename):
    with open(filename, 'rb') as f:
        header = f.read(54)
        if header[:2] != b'BM':
            return "Not a BMP file"
        
        pixel_data_offset = struct.unpack('<I', header[10:14])[0]
        f.seek(18)
        width = struct.unpack('<i', f.read(4))[0]
        height = abs(struct.unpack('<i', f.read(4))[0])
        f.seek(28)
        bpp = struct.unpack('<H', f.read(2))[0]
        
        print(f"Width: {width}, Height: {height}, BPP: {bpp}, Offset: {pixel_data_offset}")
        
        f.seek(pixel_data_offset)
        data = f.read()
        
        bytes_per_pixel = bpp // 8
        row_size = ((width * bytes_per_pixel + 3) // 4) * 4
        
        min_x, min_y = width, height
        max_x, max_y = 0, 0
        found = False
        
        for y_bmp in range(height):
            row_start = y_bmp * row_size
            for x in range(width):
                pixel_start = row_start + x * bytes_per_pixel
                pixel = data[pixel_start : pixel_start + bytes_per_pixel]
                
                is_bg = True
                if bpp == 32:
                    # BGRA
                    alpha = pixel[3]
                    # If alpha is 0, it's background. If alpha is 255, it's content.
                    if alpha > 10:
                        is_bg = False
                elif bpp == 24:
                    # BGR. Assume white is background.
                    if pixel[0] < 240 or pixel[1] < 240 or pixel[2] < 240:
                        is_bg = False
                
                if not is_bg:
                    found = True
                    actual_y = height - 1 - y_bmp
                    if x < min_x: min_x = x
                    if x > max_x: max_x = x
                    if actual_y < min_y: min_y = actual_y
                    if actual_y > max_y: max_y = actual_y
        
        if not found:
            return "No content found"
        return (min_x, min_y, max_x, max_y)

if __name__ == "__main__":
    import sys
    if len(sys.argv) > 1:
        print(get_bbox(sys.argv[1]))
