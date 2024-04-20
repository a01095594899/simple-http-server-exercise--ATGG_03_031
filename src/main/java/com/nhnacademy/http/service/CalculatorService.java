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

        String[] cmd = new String[]{"java","-jar",calculatorJar,a,op,b};
        ProcessBuilder processBuilder = new ProcessBuilder(cmd);

        log.debug("calculator-Jar:{}", calculatorJar );
        StringBuilder result = new StringBuilder();

        try {
            Process process = processBuilder.start();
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
