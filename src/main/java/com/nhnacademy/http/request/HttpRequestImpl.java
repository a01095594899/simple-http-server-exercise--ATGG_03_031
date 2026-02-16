/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http.request;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class HttpRequestImpl implements HttpRequest {

    private final Socket client;

    private final Map<String,Object> headerMap = new HashMap<>();
    private final Map<String,Object> attributeMap = new HashMap<>();
    private final static String KEY_HTTP_METHOD = "HTTP-METHOD";
    private final static String KEY_QUERY_PARAM_MAP = "HTTP-QUERY-PARAM-MAP";
    private final static String KEY_REQUEST_PATH="HTTP-REQUEST-PATH";
    private final static String HEADER_DELIMER=":";

    public HttpRequestImpl(Socket socket) {
        this.client = socket;
        initialize();
    }

    private void initialize() {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(client.getInputStream()));

            // 1) request line + headers 읽기
            while (true) {
                String line = bufferedReader.readLine();
                log.debug("line:{}", line);

                if (isFirstLine(line)) {
                    parseHttpRequestInfo(line);
                } else if (isEndLine(line)) {
                    // ✅ 여기서만 헤더 끝!
                    break;
                } else {
                    parseHeader(line);
                }
            }

            // ✅ 2) 헤더 다 읽고 난 "다음"에 body 처리 (while 밖!)
            String method = getMethod();
            Object clObj = headerMap.get("Content-Length");
            String contentLengthStr = clObj == null ? null : String.valueOf(clObj);

            Object ctObj = headerMap.get("Content-Type");
            String contentType = ctObj == null ? null : String.valueOf(ctObj);

            if ("POST".equalsIgnoreCase(method) && contentLengthStr != null) {
                int contentLength = Integer.parseInt(contentLengthStr.trim());

                char[] bodyChars = new char[contentLength];
                int readTotal = 0;
                while (readTotal < contentLength) {
                    int r = bufferedReader.read(bodyChars, readTotal, contentLength - readTotal);
                    if (r == -1) break;
                    readTotal += r;
                }

                String body = new String(bodyChars, 0, readTotal);
                log.debug("body:{}", body);

                if (contentType != null && contentType.toLowerCase().startsWith("application/x-www-form-urlencoded")) {
                    Map<String, String> bodyMap = new HashMap<>();

                    String[] pairs = body.split("&");
                    for (String pair : pairs) {
                        int eq = pair.indexOf('=');
                        if (eq < 0) continue;

                        String k = pair.substring(0, eq);
                        String v = pair.substring(eq + 1);

                        String key = URLDecoder.decode(k, StandardCharsets.UTF_8);
                        String value = URLDecoder.decode(v, StandardCharsets.UTF_8);
                        bodyMap.put(key.trim(), value.trim());
                    }

                    Map<String, String> paramMap = getParameterMap();
                    if (paramMap == null) paramMap = new HashMap<>();
                    paramMap.putAll(bodyMap);
                    headerMap.put(KEY_QUERY_PARAM_MAP, paramMap);
                }
            }

        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public String getMethod() {
        return String.valueOf(headerMap.get(KEY_HTTP_METHOD));
    }
    @Override
    public String getParameter(String name) {
        Map<String, String> map=getParameterMap();
        if(map==null) return null;
        return map.get(name);
    }

    @Override
    public Map<String, String> getParameterMap() {
        return (Map<String, String>) headerMap.get(KEY_QUERY_PARAM_MAP);
    }

    @Override
    public String getHeader(String name) {
        Object v=headerMap.get(name);
        return v==null?null:String.valueOf(v);
    }
    @Override
    public void setAttribute(String name, Object o) {
        attributeMap.put(name,o);
    }
    @Override
    public Object getAttribute(String name) {
        return attributeMap.get(name);
    }
    @Override
    public String getRequestURI() {
        return String.valueOf(headerMap.get(KEY_REQUEST_PATH));
    }

    private boolean isFirstLine(String line){
        if (line == null) return false;
        return line.startsWith("GET ") || line.startsWith("POST ");
    }

    private boolean isEndLine(String s){
        return Objects.isNull(s) || s.equals("") ? true : false;
    }

    private void parseHeader(String s){
        int idx = s.indexOf(':');
        if (idx < 0) {
            // ':' 없는 이상한 라인(접속 문제/파싱 꼬임/라인폴딩 등)은 무시
            log.debug("skip header line(no colon): {}", s);
            return;
        }

        String key = s.substring(0, idx).trim();
        String value = s.substring(idx + 1).trim();

        if(!key.isEmpty()) {
            headerMap.put(key, value);
        }
    }

    private void parseHttpRequestInfo(String s) {
        String arr[] = s.split(" ");
        //http method parse
        if (arr.length > 0) {
            headerMap.put(KEY_HTTP_METHOD, s.split(" ")[0]);
        }
        //query parameter parse
        if (arr.length > 2) {
            Map<String, String> queryMap = new HashMap<>();
            int questionIndex = arr[1].indexOf("?");
            String httpRequestPath;

            if(questionIndex>0){
                httpRequestPath = arr[1].substring(0, questionIndex);
            }else{
                httpRequestPath = arr[1];
            }

            String queryString = arr[1].substring(questionIndex + 1, arr[1].length());

            if (Objects.nonNull(queryString) && !httpRequestPath.equals(queryString) ) {
                String qarr[] = queryString.split("&");
                for (String q : qarr) {
                    String key = q.split("=")[0];
                    String value = q.split("=")[1];
                    log.debug("key:{},value={}", key, value);
                    queryMap.put(key.trim(), value.trim());
                }
            }

            //path 설정
            headerMap.put(KEY_REQUEST_PATH, httpRequestPath);

            //queryMap 설정
            headerMap.put(KEY_QUERY_PARAM_MAP, queryMap);
        }
    }

}
