import struct

def crop_bmp(input_file, output_file, bbox):
    min_x, min_y, max_x, max_y = bbox
    with open(input_file, 'rb') as f:
        header = f.read(54)
        width = struct.unpack('<i', header[18:22])[0]
        height = abs(struct.unpack('<i', header[22:26])[0])
        bpp = struct.unpack('<H', header[28:30])[0]
        pixel_data_offset = struct.unpack('<I', header[10:14])[0]
        
        f.seek(pixel_data_offset)
        all_pixels = f.read()
    
    new_width = max_x - min_x + 1
    new_height = max_y - min_y + 1
    bytes_per_pixel = bpp // 8
    
    # BMP rows are padded to 4 bytes
    old_row_size = ((width * bytes_per_pixel + 3) // 4) * 4
    new_row_size = ((new_width * bytes_per_pixel + 3) // 4) * 4
    
    new_pixel_data = bytearray(new_row_size * new_height)
    
    for y_new in range(new_height):
        # Map back to old y
        actual_y = min_y + (new_height - 1 - y_new)
        # Convert actual_y back to BMP y (bottom-up)
        y_old_bmp = height - 1 - actual_y
        
        if y_old_bmp < 0 or y_old_bmp >= height: continue
        
        old_offset = y_old_bmp * old_row_size + min_x * bytes_per_pixel
        new_offset = y_new * new_row_size
        
        if old_offset < 0 or old_offset + new_width * bytes_per_pixel > len(all_pixels): continue
        
        new_pixel_data[new_offset : new_offset + new_width * bytes_per_pixel] = \
            all_pixels[old_offset : old_offset + new_width * bytes_per_pixel]
            
    # Write new BMP
    with open(output_file, 'wb') as f:
        # Update header
        new_header = bytearray(header)
        new_header[18:22] = struct.pack('<i', new_width)
        new_header[22:26] = struct.pack('<i', new_height)
        new_size = 54 + len(new_pixel_data)
        new_header[2:6] = struct.pack('<I', new_size)
        f.write(new_header)
        f.write(new_pixel_data)

# BBOX for new logo: (187, 748, 434, 992)
# Let's add 20px padding
crop_bbox = (187-20, 748-20, 434+20, 992+20)
crop_bmp('temp_new.bmp', 'logo_cropped_new.bmp', crop_bbox)
print("Cropped BMP created.")
