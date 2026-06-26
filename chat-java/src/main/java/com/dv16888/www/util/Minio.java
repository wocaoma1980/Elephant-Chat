package com.dv16888.www.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Service
@NoArgsConstructor
@AllArgsConstructor
public class Minio {
	@Value("${minio.endpoint}")
	private String endpoint;

	@Value("${minio.access-key}")
	private String accessKey;

	@Value("${minio.secret-key}")
	private String secretKey; 
	
	private String buckname = "chat-pics";
	static Logger logger = LogManager.getLogger(Minio.class);
	public void savingintominio(String picId, byte[] pic) {
		try {
			logger.info(endpoint);
			logger.info(accessKey);
			logger.info(secretKey);
//			192.168.110.220
			MinioClient	minioClient =
	                MinioClient.builder()
	                        .endpoint(endpoint)

	                        .credentials("minio", "minioadmin123")

	                        .build();
			logger.info("minio intialized");
			 boolean found =
	                 minioClient.bucketExists(BucketExistsArgs.builder().bucket(buckname).build());

	         if (!found) {
			minioClient.makeBucket(MakeBucketArgs.builder().bucket(buckname).build());
	         }
//	         byte[] compressedImage = compressImage(pic);

	         // Upload the compressed image to MinIO
	         
	         minioClient.putObject(
	                 PutObjectArgs.builder()
	                              .bucket(buckname)
	                              .object(String.valueOf(picId))
	                              .stream(new ByteArrayInputStream(pic), pic.length, -1)
	                              .contentType("application/octet-stream")
	                              .build()
	             );
	         logger.info("Byte array uploaded successfully.");
        } catch (Exception e) {
        	logger.info("error " + e);
            e.printStackTrace();
        }
	}
	public byte[] getimage(String picId) {
		 try {
//			 192.168.0.26
		 MinioClient minioClient =
	                MinioClient.builder()
	                           .endpoint(endpoint) // replace with your MinIO server URL
	                           .credentials(accessKey, secretKey)
	                           .build();

	            // Bucket name and object name
//	            String bucketName = "";
	            String objectName = picId;

	            // Download the object as an InputStream
	            InputStream stream = minioClient.getObject(
	                GetObjectArgs.builder()
	                             .bucket(buckname)
	                             .object(objectName)
	                             .build()
	            );
	            logger.info("minio intialized");
	            // Convert InputStream to byte array
	            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
	            byte[] buffer = new byte[1024];
	            int bytesRead;
	            while ((bytesRead = stream.read(buffer)) != -1) {
	                byteArrayOutputStream.write(buffer, 0, bytesRead);
	            }

	            byte[] byteArray = byteArrayOutputStream.toByteArray();

	            // Close the streams
	            stream.close();
	            byteArrayOutputStream.close();

	            logger.info("Object downloaded successfully.");
	            return byteArray;
	            // You can now use the byteArray as needed
	        } catch (MinioException e) {
	            System.err.println("Error occurred: " + e);
	        } catch (IOException e) {
	            e.printStackTrace();
	        } catch (InvalidKeyException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (NoSuchAlgorithmException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IllegalArgumentException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		 return null;

	    }
//	 private byte[] compressImage(byte[] imageBytes) throws IOException {
//	        // Convert byte array to BufferedImage
//	        InputStream inputStream = new ByteArrayInputStream(imageBytes);
//	        BufferedImage image = ImageIO.read(inputStream);
//
//	        // Get a JPEG writer
//	        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
//	        ImageWriter writer = writers.next();
//
//	        // Set the compression quality
//	        ImageWriteParam param = writer.getDefaultWriteParam();
//	        if (param.canWriteCompressed()) {
//	            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
//	            param.setCompressionQuality(0.75f); // Adjust quality as needed
//	        }
//
//	        // Write the compressed image to a byte array
//	        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//	        try (ImageOutputStream ios = ImageIO.createImageOutputStream(outputStream)) {
//	            writer.setOutput(ios);
//	            writer.write(null, new IIOImage(image, null, null), param);
//	        }
//	        writer.dispose();
//
//	        return outputStream.toByteArray();
//	    }



}
