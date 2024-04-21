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
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.util.Objects;

@Slf4j
public class CalculatorService implements HttpService{
    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse) {
        String calculatorJar = this.getClass().getResource("/").getPath() + "calculator.jar";

        String a = httpRequest.getParameter("a");
        String op = httpRequest.getParameter("op");
        String b = httpRequest.getParameter("b");

        //TODO#2 java -jar calculator.jar 10 + 20  명령을 실행 합니다.
        String[] cmd = new String[]{"java","-jar",calculatorJar,a,op,b};
        ProcessBuilder processBuilder = new ProcessBuilder(cmd);

        log.debug("calculator-Jar:{}", calculatorJar );
        StringBuilder result = new StringBuilder();

        try {
            //TODO#3 Process 단위로 calculator.jar 실행 됩니다.
            Process process = processBuilder.start();
            //TODO#4 BufferedReader를 사용해서 Calculator.jar 실행 후 응답을 읽습니다.
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while( Objects.nonNull(line=reader.readLine())){
                result.append(line);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Body-설정
        String responseBody = null;
        //TODO#5 Calculaotr.jar 실행후 응답되는 결과를 calc.html에 표현 합니다.
        try {
            responseBody = ResponseUtils.tryGetBodyFormFile(httpRequest.getRequestURI());
            responseBody = responseBody.replace("${a}", a);
            responseBody = responseBody.replace("${op}", op);
            responseBody = responseBody.replace("${b}", b);
            responseBody = responseBody.replace("${result}", result.toString());

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        String responseHeader = ResponseUtils.createResponseHeader(200,"UTF-8",responseBody.getBytes().length);

        //PrintWriter 응답
        try(PrintWriter bufferedWriter = httpResponse.getWriter();){
            bufferedWriter.write(responseHeader);
            bufferedWriter.write(responseBody);
            bufferedWriter.flush();
            log.debug("body:{}",responseBody.toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}

/*
    TODO#6 Calculator는 Java로 만든 간단한 cgi 프로그램 입니다. 웹 서버는 모든 요청을 받아 외부 프로그램을 실행 합니다.
     CGI 프로그램은 하나에 요청을 하나의 process가 실행 합니다.
     요청을 보다 효율적으로 처리하기위해서 CGI 방식 보다는 Multi Thread 기반으로 처리해야 합니다.
*/