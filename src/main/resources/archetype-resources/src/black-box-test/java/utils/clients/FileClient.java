#parse("/__ftp_flags_helper.vm")
#parse("/__docker_compose_helper.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.clients;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client helper for writing files to trigger file-based consumer routes in black-box tests.
 */
public class FileClient {

  private static final Logger log = LoggerFactory.getLogger(FileClient.class);

#if($interfaces.contains("FILE"))
  /**
   * How long to wait for the file consumer to pick up a dropped file. The consumer polls with
   * readLock=changed, so a file is normally gone within a few seconds.
   */
  private static final long FILE_CONSUMED_TIMEOUT_MS = 30_000;

  /**
   * Writes a file to the file consumer's input directory and blocks until the consumer has
   * finished with it. The file consumer route polls this directory for new files.
   */
  public void writeFile(String directory, String fileName, String content) {
    try {
      Path dir = Path.of(directory);
      Files.createDirectories(dir);
      Files.writeString(dir.resolve(fileName), content, StandardCharsets.UTF_8);
      log.info("Wrote file: {}/{}", directory, fileName);
    } catch (Exception e) {
      throw new RuntimeException("Failed to write file: " + directory + "/" + fileName, e);
    }
    awaitFileConsumed(directory, fileName);
  }

  public void writeFileBinary(String directory, String fileName, byte[] content) {
    try {
      Path dir = Path.of(directory);
      Files.createDirectories(dir);
      Files.write(dir.resolve(fileName), content);
      log.info("Wrote binary file: {}/{}", directory, fileName);
    } catch (Exception e) {
      throw new RuntimeException("Failed to write file: " + directory + "/" + fileName, e);
    }
    awaitFileConsumed(directory, fileName);
  }

  /**
   * Blocks until the file consumer has moved the file out of the input directory.
   *
   * <p>Camel moves a consumed file (to {@code .done}, or {@code .error} on failure) only when its
   * exchange completes, i.e. after every backend call for it has been made. Waiting for that is
   * what keeps one test's backend calls out of the next test's window: an error scenario whose
   * validator asserts nothing (no queryable backend) would otherwise return before the app has
   * even picked the file up, and its late backend call would land after the next test has reset
   * WireMock - e.g. a CreateOrdersBatch test seeing 5 SOAP calls instead of 3.
   */
  private void awaitFileConsumed(String directory, String fileName) {
    Path file = Path.of(directory).resolve(fileName);
    long deadline = System.currentTimeMillis() + FILE_CONSUMED_TIMEOUT_MS;
    while (Files.exists(file)) {
      if (System.currentTimeMillis() > deadline) {
        throw new IllegalStateException("File consumer did not pick up " + file + " within "
            + FILE_CONSUMED_TIMEOUT_MS + " ms");
      }
      try {
        Thread.sleep(100);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new IllegalStateException("Interrupted while waiting for " + file, e);
      }
    }
    log.info("File consumed: {}", file);
  }
#end

#if($interfaces.contains("AWSS3"))
  /**
   * Uploads a file to an S3 bucket via LocalStack.
   */
  public void uploadToS3(String bucket, String key, String content) {
    try (var client = software.amazon.awssdk.services.s3.S3Client.builder()
        .endpointOverride(java.net.URI.create("http://localhost:4566"))
        .region(software.amazon.awssdk.regions.Region.US_EAST_1)
        .credentialsProvider(software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create(
            software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create("test", "test")))
        .forcePathStyle(true)
        .build()) {
      client.putObject(
          software.amazon.awssdk.services.s3.model.PutObjectRequest.builder()
              .bucket(bucket)
              .key(key)
              .build(),
          software.amazon.awssdk.core.sync.RequestBody.fromString(content));
      log.info("Uploaded to S3: s3://{}/{}", bucket, key);
    } catch (Exception e) {
      throw new RuntimeException("Failed to upload to S3: " + bucket + "/" + key, e);
    }
  }

  public void uploadToS3Binary(String bucket, String key, byte[] content) {
    try (var client = software.amazon.awssdk.services.s3.S3Client.builder()
        .endpointOverride(java.net.URI.create("http://localhost:4566"))
        .region(software.amazon.awssdk.regions.Region.US_EAST_1)
        .credentialsProvider(software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create(
            software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create("test", "test")))
        .forcePathStyle(true)
        .build()) {
      client.putObject(
          software.amazon.awssdk.services.s3.model.PutObjectRequest.builder()
              .bucket(bucket)
              .key(key)
              .build(),
          software.amazon.awssdk.core.sync.RequestBody.fromBytes(content));
      log.info("Uploaded binary to S3: s3://{}/{}", bucket, key);
    } catch (Exception e) {
      throw new RuntimeException("Failed to upload to S3: " + bucket + "/" + key, e);
    }
  }
#end

#if($interfaces.contains("SFTP"))
  /**
   * Uploads a file to the SFTP consumer's input directory on the real sftp-server container (via JSch).
   * The SFTP consumer route polls this directory for new files.
   */
  public void uploadToSftp(String remoteDir, String fileName, String content) {
    uploadToSftp(remoteDir, fileName, content.getBytes(StandardCharsets.UTF_8));
  }

  public void uploadToSftpBinary(String remoteDir, String fileName, byte[] content) {
    uploadToSftp(remoteDir, fileName, content);
  }

  private void uploadToSftp(String remoteDir, String fileName, byte[] content) {
    com.jcraft.jsch.Session session = null;
    com.jcraft.jsch.ChannelSftp channel = null;
    try {
      com.jcraft.jsch.JSch jsch = new com.jcraft.jsch.JSch();
      session = jsch.getSession("camelbee", "localhost", 22);
      session.setPassword("camelbee");
      session.setConfig("StrictHostKeyChecking", "no");
      session.connect(10000);

      channel = (com.jcraft.jsch.ChannelSftp) session.openChannel("sftp");
      channel.connect(10000);

      for (String segment : remoteDir.split("/")) {
        if (segment.isEmpty()) {
          continue;
        }
        try {
          channel.cd(segment);
        } catch (com.jcraft.jsch.SftpException e) {
          channel.mkdir(segment);
          channel.cd(segment);
        }
      }

      channel.put(new java.io.ByteArrayInputStream(content), fileName);
      log.info("Uploaded to SFTP: {}/{}", remoteDir, fileName);
    } catch (Exception e) {
      throw new RuntimeException("Failed to upload to SFTP: " + remoteDir + "/" + fileName, e);
    } finally {
      if (channel != null && channel.isConnected()) {
        channel.disconnect();
      }
      if (session != null && session.isConnected()) {
        session.disconnect();
      }
    }
  }
#end

#if($hasFtpInterface)
  /**
   * Uploads a file to the FTP consumer's input directory on the real ftp-server container.
   * The FTP consumer route polls this directory for new files.
   */
  public void uploadToFtp(String remoteDir, String fileName, String content) {
    uploadToFtp(remoteDir, fileName, content.getBytes(StandardCharsets.UTF_8));
  }

  public void uploadToFtpBinary(String remoteDir, String fileName, byte[] content) {
    uploadToFtp(remoteDir, fileName, content);
  }

  private void uploadToFtp(String remoteDir, String fileName, byte[] content) {
    org.apache.commons.net.ftp.FTPClient client = new org.apache.commons.net.ftp.FTPClient();
    try {
      client.connect("localhost", 21);
      client.login("camelbee", "camelbee");
      client.enterLocalPassiveMode();
      client.setFileType(org.apache.commons.net.ftp.FTP.BINARY_FILE_TYPE);

      for (String segment : remoteDir.split("/")) {
        if (segment.isEmpty()) {
          continue;
        }
        if (!client.changeWorkingDirectory(segment)) {
          client.makeDirectory(segment);
          client.changeWorkingDirectory(segment);
        }
      }

      try (InputStream is = new java.io.ByteArrayInputStream(content)) {
        if (!client.storeFile(fileName, is)) {
          throw new RuntimeException("FTP storeFile returned false for " + remoteDir + "/" + fileName
              + " (reply: " + client.getReplyString() + ")");
        }
      }
      log.info("Uploaded to FTP: {}/{}", remoteDir, fileName);
    } catch (IOException e) {
      throw new RuntimeException("Failed to upload to FTP: " + remoteDir + "/" + fileName, e);
    } finally {
      try {
        if (client.isConnected()) {
          client.logout();
          client.disconnect();
        }
      } catch (IOException ignored) {
        // best-effort cleanup
      }
    }
  }
#end

  public String readResource(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  public byte[] readResourceBinary(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return is.readAllBytes();
    } catch (IOException e) { throw new RuntimeException(e); }
  }
}
