package com.orc.amztools;

// DownloadExample.java
// This example is for use with the Selling Partner API for Reports, Version: 2021-06-30
// and the Selling Partner API for Feeds, Version: 2021-06-30
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.zip.GZIPInputStream;

import com.amazon.spapi.documents.CompressionAlgorithm;
import com.amazon.spapi.documents.DownloadBundle;
import com.amazon.spapi.documents.DownloadHelper;
import com.amazon.spapi.documents.DownloadSpecification;
import com.amazon.spapi.documents.exception.CryptoException;
import com.amazon.spapi.documents.exception.HttpResponseException;
import com.amazon.spapi.documents.exception.MissingCharsetException;
import com.amazon.spapi.documents.impl.AESCryptoStreamFactory;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import com.squareup.okhttp.ResponseBody;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Example that downloads a document.
 */
public class DownloadExample {
    private static final Logger log = LoggerFactory.getLogger(DownloadExample.class);
    //final DownloadHelper downloadHelper = new DownloadHelper.Builder().build();
    // public static void main(String args[]) {
    //     String url = "<URL from the getFeedDocument/getReportDocument response>";
    //     String compressionAlgorithm = "<compressionAlgorithm from the getFeedDocument/getReportDocument response>";

    //     DownloadExample obj = new DownloadExample();
    //     try {
    //         obj.download(url, compressionAlgorithm);
    //     } catch (IOException e) {
    //         // Handle exception here.
    //     } catch (IllegalArgumentException e) {
    //         // Handle exception here.
    //     }
    // }

    /**
     * Download and optionally decompress the document retrieved from the given url.
     *
     * @param url                  the url pointing to a document
     * @param compressionAlgorithm the compressionAlgorithm used for the document
     * @throws IOException              when there is an error reading the response
     * @throws IllegalArgumentException when the charset is missing
     */
    public String download(String url, String compressionAlgorithm) throws IOException, IllegalArgumentException {
        StringBuffer sBuffer = new StringBuffer();
        OkHttpClient httpclient = new OkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        Response response = httpclient.newCall(request).execute();
        if (!response.isSuccessful()) {
            System.out.println(
                    String.format("Call to download content was unsuccessful with response code: %d and message: %s",
                            response.code(), response.message()));
            return sBuffer.toString();
        }

        try (ResponseBody responseBody = response.body()) {
            MediaType mediaType = MediaType.parse(response.header("Content-Type"));
            Charset charset = mediaType.charset();
            if (charset == null) {
                throw new IllegalArgumentException(String.format(
                        "Could not parse character set from '%s'", mediaType.toString()));
            }

            Closeable closeThis = null;
            try {
                InputStream inputStream = responseBody.byteStream();
                closeThis = inputStream;

                if ("GZIP".equals(compressionAlgorithm)) {
                    inputStream = new GZIPInputStream(inputStream);
                    closeThis = inputStream;
                }

                // This example assumes that the download content has a charset in the
                // content-type header, e.g.
                // text/plain; charset=UTF-8
                if ("text".equals(mediaType.type()) && "plain".equals(mediaType.subtype())) {
                    InputStreamReader inputStreamReader = new InputStreamReader(inputStream, charset);
                    BufferedReader reader = new BufferedReader(inputStreamReader);
                    closeThis = reader;

                    String line;
                    do {
                        line = reader.readLine();
                        // Process line by line.
                        // add by zyn
                        //System.out.println(line);
                        if(line !=null)sBuffer.append(line);
                        // end by zyn
                    } while (line != null);
                }else if("text".equals(mediaType.type()) && "xml".equals(mediaType.subtype())){
                    InputStreamReader inputStreamReader = new InputStreamReader(inputStream, charset);
                    BufferedReader reader = new BufferedReader(inputStreamReader);
                    closeThis = reader;

                    String line;
                    do {
                        line = reader.readLine();
                        // Process line by line.
                        // add by zyn
                        System.out.println(line);
                        // end by zyn
                    } while (line != null);
                } else {
                    // Handle content with binary data/other media types here.
                    log.error("mediaType={}",mediaType.type());
                }
            } finally {
                if (closeThis != null) {
                    closeThis.close();
                }
            }
        }

        return sBuffer.toString();
    }
    // public void downloadAndDecrypt(String key, String initializationVector, String url, String compressionAlgorithm) {
    //     AESCryptoStreamFactory aesCryptoStreamFactory =  new AESCryptoStreamFactory.Builder(key, initializationVector).build();
    
    //     DownloadSpecification downloadSpec = new DownloadSpecification.Builder(aesCryptoStreamFactory, url)
    //       .withCompressionAlgorithm(CompressionAlgorithm.fromEquivalent(compressionAlgorithm))
    //       .build();
    
    //     try (DownloadBundle downloadBundle = downloadHelper.download(downloadSpec)) {
    //       // This example assumes that the downloaded file has a charset in the content type, e.g.
    //       // text/plain; charset=UTF-8
    //       try (BufferedReader reader = downloadBundle.newBufferedReader()) {
    //         String line;
    //         do {
    //           line = reader.readLine();
    //           // Process the decrypted line.
    //         } while (line != null);
    //       }
    //     }
    //     catch (CryptoException | HttpResponseException | IOException | MissingCharsetException e) {
    //         // Handle exception here.
    //         e.printStackTrace();
    //     }
    //   }
}