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

package com.nhnacademy.http.service;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.util.CounterUtils;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@Slf4j
public class IndexHttpService implements HttpService{

    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse) {

        //Body-설정
        String responseBody = null;

        try {
            responseBody = ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI());   //클라이언트가 요청한 URI,해당 파일 내용 읽어서 문자열로 변환(index.html파일 전체 문자열로)->Body 설정
            //TODO#9 CounterUtils.increaseAndGet()를 이용해서 context에 있는 counter 값을 증가시키고, 반환되는 값을 index.html에 반영 합니다.
            //${count} <-- counter 값을 치환 합니다.
            responseBody = responseBody.replace("${count}",String.valueOf(CounterUtils.increaseAndGet()));  //HTML안 ${count}라는 문자열 있다고 가정, 서버 전역 카운터 1증가,그 증가값을 ${count}에 넣음

            String userId=httpRequest.getParameter("userId");
            if(userId==null||"null".equals(userId)) userId="";
            responseBody=responseBody.replace("${userId}",userId);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        byte[] bodyBytes=responseBody.getBytes(StandardCharsets.UTF_8);
        //Header-설정
        String responseHeader = ResponseUtils.createResponseHeader(200,"UTF-8",bodyBytes.length);  //HTTP 응답헤더 생성 : 상태코드:200(성공),문자셋:UTF-8, Content-Length:바디 길이

        //PrintWriter 응답    응답 전송
        try(PrintWriter bufferedWriter = httpResponse.getWriter();){    //소켓 OutputStream을 감싼 PrintWriter 가져옴, 자동 close(try-resource)
            bufferedWriter.write(responseHeader);   //1.헤더 먼저 쓰고
            bufferedWriter.write(responseBody);     //2.바디 쓰고
            bufferedWriter.flush();                 //3.flush로 실제 전송
            log.debug("body:{}",responseBody.toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
