package com.nhnacademy.http.service;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class RegisterService implements HttpService{

    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse){
        String responseBody=null;

        try {
            responseBody= ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI());    //첫째줄 요청경로
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        String responseHeader=ResponseUtils.createResponseHeader(200,"UTF-8",responseBody.getBytes().length);

        try(PrintWriter bufferedWriter=httpResponse.getWriter();) {
            bufferedWriter.write(responseHeader);
            bufferedWriter.write(responseBody);
            bufferedWriter.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void doPost(HttpRequest httpRequest, HttpResponse httpResponse) {
        // POST /register.html : x-www-form-urlencoded body에서 userId 추출 후 301 redirect
        // form 필드명: userId, userPassword, userEmail
        String userId = httpRequest.getParameter("userId");
        String userPassword = httpRequest.getParameter("userPassword");
        String userEmail = httpRequest.getParameter("userEmail");

        // 디버깅 로그 (비밀번호는 보통 마스킹 권장)
        log.debug("userId: {}", userId);
        log.debug("userPassword length: {}", userPassword == null ? 0 : userPassword.length());
        log.debug("userEmail: {}", userEmail);
        log.debug("paramMap={}", httpRequest.getParameterMap());
        log.debug("userId={}", httpRequest.getParameter("userId"));


        // userId를 query param으로 안전하게 인코딩
        String encodedUserId = userId == null ? "" : URLEncoder.encode(userId, StandardCharsets.UTF_8);

        // 요구사항: Location: http://localhost:8080/index.html?userId=marco (절대경로)
        // Host 헤더를 기반으로 만들면 포트가 달라도 동작함.
        String host = httpRequest.getHeader("Host"); // 예: localhost:8080
        if (host == null || host.isBlank()) {
            host = "localhost:8080"; // fallback
        }
        String location = "http://" + host + "/index.html?userId=" + encodedUserId;

        // 301 응답 (body 없어도 됨)
        String responseHeader = "HTTP/1.1 301 Moved Permanently\r\n" +
                "Location: " + location + "\r\n" +
                "Content-Length: 0\r\n" +
                "\r\n";

        try (PrintWriter writer = httpResponse.getWriter()) {
            writer.write(responseHeader);
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
