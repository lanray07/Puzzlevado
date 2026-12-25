
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;

// Export the app viewport from the project's 1280x800 Android QA captures.
// Retain native pixels, excluding the 24px status and 56px navigation areas.
class TabletScreens {
    public static void main(String[] args) throws Exception {
        var root = Path.of("deliverables/store-assets");
        var source = root.resolve("screenshots");
        var target = root.resolve("amazon");
        var screens = new String[]{"home","photo","jigsaw","memory","slide","daily","albums","voice","reveal"};
        var order = new int[]{1,3,2,4,5,9,6,7,8};
        try (var locales = Files.list(source)) {
            for (var folder : locales.filter(Files::isDirectory).sorted().toList()) {
                var out = Files.createDirectories(target.resolve(folder.getFileName()));
                for (int i=0; i<order.length; ++i) {
                    int id = order[i];
                    var name = screens[id-1];
                    var file = folder.resolve("0"+id+"-"+name+".jpg");
                    var image = ImageIO.read(file.toFile());
                    if (image.getWidth()!=1280 || image.getHeight()!=800 ||
                        (image.getRGB(640,761)&0xffffff)!=0xedf6ff &&
                        (image.getRGB(640,761)&0xffffff)!=0xeff7ff)
                        throw new IllegalArgumentException("Verify viewport for "+file);
                    var app = image.getSubimage(0,24,1280,720);
                    var png = out.resolve("0"+(i+1)+"-"+name+".png").toFile();
                    ImageIO.write(app,"png",png);
                    var check = ImageIO.read(png);
                    if (!Arrays.equals(image.getRGB(0,24,1280,720,null,0,1280),
                                       check.getRGB(0,0,1280,720,null,0,1280)))
                        throw new IllegalStateException("Pixel mismatch for "+file);
                }
                System.out.println(out);
            }
        }
    }
}
