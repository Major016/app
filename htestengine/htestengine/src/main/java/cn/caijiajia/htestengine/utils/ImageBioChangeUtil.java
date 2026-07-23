//package cn.caijiajia.htestengine.utils;
//
//import java.awt.image.BufferedImage;
//import java.io.*;
//import java.net.HttpURLConnection;
//import java.net.URL;
//
//import javax.imageio.ImageIO;
//
//
//import com.alibaba.csp.sentinel.util.StringUtil;
//import lombok.extern.slf4j.Slf4j;
//import sun.misc.BASE64Decoder;
//import sun.misc.BASE64Encoder;
//
///**
// * @Author hanmei
// * @Description
// * @Date 2024/9/3 10:18
// **/
//@Slf4j
//public class ImageBioChangeUtil {
//    static BASE64Encoder encoder = new sun.misc.BASE64Encoder();
//    static BASE64Decoder decoder = new sun.misc.BASE64Decoder();
//
//    //将二进制转为图片
//    public static void binaryToImage(String filePath , byte[] binaryData){
//        if(binaryData==null) {
//            return ;
//        }
//        // 假设这是你的二进制数据，代表一个图片文件的内容
//        //byte[] binaryData = ...;
//
//        // 图片要保存的路径
//        //String filePath = "output.jpg";
//
//        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
//            bos.write(binaryData);
//            System.out.println("图片已经被保存至：" + filePath);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    public static File convertToPng(String outputPath,byte[] binaryData) {
//        // 假设二进制数据是一个有效的图片格式的字节流，这里使用一个ByteArrayInputStream包装它
//        try{
//            ByteArrayInputStream bis = new ByteArrayInputStream(binaryData);
//            // 使用ImageIO读取图片
//            BufferedImage image = ImageIO.read(bis);
//            if (image != null) {
//                // 将读取到的BufferedImage保存为PNG格式的图片
//                File outputFile = new File(outputPath);
//                ImageIO.write(image, "PNG", outputFile);
//                log.info("图片转换成功，保存路径：{}，文件名：{}", outputPath, outputFile.getName());
//
//                return outputFile;
//            }
//        }catch (IOException e) {
//            e.printStackTrace();
//            log.info("图片转换失败：{}", e.getMessage());
//
//        }
//        return null;
//    }
//
//    //将二进制转为图片,加密后的图片二进制字符串
//    public static void base64StringToImage(String base64String,String outFilePath){
//        if(StringUtil.isNotEmpty(base64String)&&StringUtil.isNotEmpty(outFilePath)) {
//            try {
//                byte[] bytes1 = decoder.decodeBuffer(base64String);
//                convertToPng("hh.png",bytes1);
//                ByteArrayInputStream bais = new ByteArrayInputStream(bytes1);
//                BufferedImage bi1 =ImageIO.read(bais);
//                File w2 = new File(outFilePath);//可以是jpg,png格式
//                if (!w2.exists()) {   //文件不存在则创建文件，先创建目录
//                    File dir = new File(w2.getParent());
//                    dir.mkdirs();
//                    w2.createNewFile(); // 创建新文件
//                }
//                ImageIO.write(bi1, "PNG", w2);//不管输出什么格式图片，此处不需改动
//                System.out.println(w2.getName());
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    //从文件路径中获取图片转为二进制
//    public static String getImageBinary(String filePath){
//        if(StringUtil.isEmpty(filePath)) {
//            return null;
//        }
//        File f = new File(filePath);    //这里gif动态图不可以，虽然在后面也能输出gif格式，但是却不是动图
//        BufferedImage bi;
//        try {
//            bi = ImageIO.read(f);
//            ByteArrayOutputStream baos = new ByteArrayOutputStream();
//            ImageIO.write(bi, "jpg", baos);
//            byte[] bytes = baos.toByteArray();
//
//            return encoder.encodeBuffer(bytes).trim();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//    //从URl中获取图片转为二进制
//    public static String getImageBinaryFromUrl(String urlPath) throws Exception{
//        if(StringUtil.isEmpty(urlPath)) {
//            return "";
//        }
//        URL url=new URL(urlPath);
//        HttpURLConnection conn= (HttpURLConnection) url.openConnection();
//        conn.setRequestMethod("GET");
//        conn.setConnectTimeout(3000);//超时提示1秒=1000毫秒
//        InputStream inStream=conn.getInputStream();//获取输出流
//        byte[] data=readInputStream(inStream);
//        return encoder.encodeBuffer(data).trim();
//
//    }
//    //readInputStream方法
//    private static byte[] readInputStream(InputStream inStream) throws Exception{
//        ByteArrayOutputStream outStream=new ByteArrayOutputStream();
//        byte[] buffer=new byte[1024];//转换为二进制
//        int len=0;
//        while((len =inStream.read(buffer))!=-1){
//            outStream.write(buffer,0,len);
//        }
//        return  outStream.toByteArray();
//    }
//
//    public static void convertToPng1(byte[] binaryData, String outputPath) throws IOException {
//        // 假设二进制数据是一个有效的图片格式的字节流，这里使用一个ByteArrayInputStream包装它
//        try (ByteArrayInputStream bis = new ByteArrayInputStream(binaryData)) {
//            // 使用ImageIO读取图片
//            BufferedImage image = ImageIO.read(bis);
//            if (image != null) {
//                // 将读取到的BufferedImage保存为PNG格式的图片
//                File outputFile = new File(outputPath);
//                ImageIO.write(image, "PNG", outputFile);
//            }
//        }
//    }
//
//    public static void mainFun() {
//        // 示例：二进制数据替换为实际的图片数据
//        byte[] binaryData = {};
//        String outputPath = "output.png";
//
//        try {
//            convertToPng1(binaryData, outputPath);
//            System.out.println("图片转换成功，保存路径：" + outputPath);
//        } catch (IOException e) {
//            System.out.println("图片转换失败：" + e.getMessage());
//        }
//    }
//    public static void main(String[] args) {
//        String imageBinary=null;
//        try {
//            //imageBinary = getImageBinaryFromUrl("http://static01.sit.huanbeiadall.com/creditools/g3wtsvoa21vk.jpg");
//           imageBinary = getImageBinary("C:/Users/admin/Downloads/a_download/aa.png");
////            byte[] bytes={-1, -40, -1, -32, 0, 16, 74, 70, 73, 70, 0, 1, 2, 0, 0, 1, 0, 1, 0, 0, -1, -37, 0, 67, 0, 8, 6, 6, 7, 6, 5, 8, 7, 7, 7, 9, 9, 8, 10, 12, 20, 13, 12, 11, 11, 12, 25, 18, 19, 15, 20, 29, 26, 31, 30, 29, 26, 28, 28, 32, 36, 46, 39, 32, 34, 44, 35, 28, 28, 40, 55, 41, 44, 48, 49, 52, 52, 52, 31, 39, 57, 61, 56, 50, 60, 46, 51, 52, 50, -1, -37, 0, 67, 1, 9, 9, 9, 12, 11, 12, 其他 +21,268};
////            binaryToImage("C:/Users/admin/Downloads/a_download/b.png",bytes);
//        } catch (Exception e) {
//            // TODO Auto-generated catch block
//            e.printStackTrace();
//        }
//        //String filepath1 = ossStorageService.uploadJSONFile(filename,new String(result.getFileData(), Charset.defaultCharset()));
//        //方法-2、直接存文件 filepath：log_detail/17216_8_1716295472456.png 会在当前目录下生成.png文件
//        //File file = ImageBioChangeUtil.convertToPng(filename, result.getFileData());
//        //String filepath2 = ossStorageService.uploadImageFile(filename,file);
//        System.out.println(imageBinary);
//        String outFilePath= "C:/Users/admin/Downloads/a_download/cc.png";
//        base64StringToImage(imageBinary,outFilePath);
//    }
//
//
//}
