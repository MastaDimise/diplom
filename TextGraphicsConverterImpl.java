package ru.netology.graphics.image;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.net.URL;

public class TextGraphicsConverterImpl implements TextGraphicsConverter{
    private int maxWidth = Integer.MAX_VALUE;
    private int maxHeight = Integer.MAX_VALUE;
    private double maxRatio = Double.MAX_VALUE;
    private TextColorSchema schema = null;

    @Override
    public String convert(String url) throws IOException, BadImageSizeException{
        BufferedImage originalImg = ImageIO.read(new URL(url));
        if(originalImg == null){
            throw new IOException("Не удалость загрузить картинку по URL" + url);
        }

        int originalWidth = originalImg.getWidth();
        int originalHeight = originalImg.getHeight();

        if(maxRatio < Double.MAX_VALUE){
            double currentRatio = (double) originalWidth / originalHeight;
            if(currentRatio > 1){
                currentRatio = (double) originalHeight / originalWidth;
            }
            if(currentRatio > maxRatio){
                throw new BadImageSizeException(currentRatio, maxRatio);
            }
        }

        int newWidth = originalWidth;
        int newHeight = originalHeight;

        if(maxWidth < Integer.MAX_VALUE && newWidth > maxWidth){
            double ratio = (double) maxWidth / newWidth;
            newWidth = maxWidth;
            newHeight = (int) (newHeight * ratio);
        }

        if(maxHeight < Integer.MAX_VALUE && newHeight > maxHeight){
            double ratio = (double) maxHeight / newHeight;
            newHeight = maxHeight;
            newWidth = (int) (newWidth * ratio);
        }

        Image scaledImage = originalImg.getScaledInstance(newWidth, newHeight, BufferedImage.SCALE_SMOOTH);
        BufferedImage bwImg = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D graphics = bwImg.createGraphics();
        graphics.drawImage(scaledImage, 0, 0, null);
        graphics.dispose();

        WritableRaster bwRaster = bwImg.getRaster();

        TextColorSchema colorSchema = (schema != null) ? schema : new TextColorSchemaImpl();

        StringBuilder result = new StringBuilder();
        int[] pixelBuffer = new int[3];
        for (int h = 0; h < newHeight; h++){
            for (int w = 0; w < newWidth; w++){
                int color = bwRaster.getPixel(w, h, pixelBuffer) [0];
                char c = colorSchema.convert(color);
                result.append(c).append(c);
            }
            result.append("\n");
        }
        return result.toString();
    }

    @Override
    public void setMaxWidth(int width){
        this.maxWidth = width;
    }

    @Override
    public void setMaxHeight(int height){
        this.maxHeight = height;
    }

    @Override
    public void setMaxRatio(double ratio){
        this.maxRatio = ratio;
    }

    @Override
    public void setTextColorSchema(TextColorSchema schema){
        this.schema = schema;
    }
}
