package com.kylin.common.oss.handle.impl;

public class test {

    public static void main(String[] args) {
        String s = "{\n" +
                "    \"version\": \"2.0\",\n" +
                "    \"statement\": [\n" +
                "        {\n" +
                "            \"action\": [\n" +
                "                \"cos:PutObject\",\n" +
                "                \"cos:PostObject\",\n" +
                "                \"cos:InitiateMultipartUpload\",\n" +
                "                \"cos:UploadPart\",\n" +
                "                \"cos:CompleteMultipartUpload\",\n" +
                "                \"cos:ListMultipartUploads\",\n" +
                "                \"cos:AbortMultipartUpload\"\n" +
                "            ],\n" +
                "            \"effect\": \"allow\",\n" +
                "            \"resource\": [\n" +
                "                \"qcs::cos:"  + ":uid/"
                 + "/*\"\n" +
                "            ]\n" +
                "        }\n" +
                "    ]\n" +
                "}";
        System.out.println(s);
    }
}
