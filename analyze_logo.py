import struct

def get_bbox(filename):
    with open(filename, 'rb') as f:
        # BMP Header
        header = f.read(54)
        if header[:2] != b'BM':
            return "Not a BMP file"
        
        width = struct.unpack('<i', header[18:22])[0]
        height = abs(struct.unpack('<i', header[22:26])[0])
        bpp = struct.unpack('<H', header[28:30])[0]
        
        print(f"Width: {width}, Height: {height}, BPP: {bpp}")
        
        pixel_data_offset = struct.unpack('<I', header[10:14])[0]
        f.seek(pixel_data_offset) # Go to pixel data
        
        min_x, min_y = width, height
        max_x, max_y = 0, 0
        found = False
        
        bytes_per_pixel = bpp // 8
        row_size = ((width * bytes_per_pixel + 3) // 4) * 4
        
        for y in range(height):
            row_data = f.read(row_size)
            if not row_data: break
            for x in range(width):
                pixel = row_data[x*bytes_per_pixel : (x+1)*bytes_per_pixel]
                if len(pixel) < bytes_per_pixel: continue
                
                is_background = True
                if bytes_per_pixel == 4:
                    # BGRA
                    alpha = pixel[3]
                    if alpha > 2: # Very sensitive to any non-transparent pixel
                        is_background = False
                elif bytes_per_pixel == 3:
                    # BGR
                    if pixel[0] < 250 or pixel[1] < 250 or pixel[2] < 250:
                        is_background = False
                
                if not is_background:
                    found = True
                    if x < min_x: min_x = x
                    if x > max_x: max_x = x
                    # y is from bottom in BMP
                    actual_y = height - 1 - y
                    if actual_y < min_y: min_y = actual_y
                    if actual_y > max_y: max_y = actual_y
        
        if not found:
            return "No logo found"
        
        return (min_x, min_y, max_x, max_y)

bbox = get_bbox('frontend/public/logo.bmp')
print(f"BBOX: {bbox}")
