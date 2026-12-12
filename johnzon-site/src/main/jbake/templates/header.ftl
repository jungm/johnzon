<#--
  Licensed to the Apache Software Foundation (ASF) under one
  or more contributor license agreements.  See the NOTICE file
  distributed with this work for additional information
  regarding copyright ownership.  The ASF licenses this file
  to you under the Apache License, Version 2.0 (the
  "License"); you may not use this file except in compliance
  with the License.  You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing,
  software distributed under the License is distributed on an
  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
  KIND, either express or implied.  See the License for the
  specific language governing permissions and limitations
  under the License.
-->
<#include "icons.ftl">
<#assign navigation = {"docs":"Documentation", "download":"Download", "community":"Community", "security":"Security"}>
<#assign guides = {"guide":"docs/", "core":"docs/core/", "mapper":"docs/mapper/", "jsonb":"docs/jsonb/", "jaxrs":"docs/jaxrs/", "websocket":"docs/websocket/", "extras":"docs/extras/"}>
<#assign pagesByUri = {}>
<#list pages as page>
  <#assign pagesByUri += {page.uri?remove_ending("index.html"):page}>
</#list>
<#assign uri = (content.uri!'')?remove_ending('index.html')>
<#assign home = home!false>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><#if home>Apache Johnzon — JSON-P and JSON-B for Java<#else>${(content.title!'Page not found')?html} — Apache Johnzon</#if></title>
  <meta name="description" content="${(content.description!'Apache Johnzon implements JSON Processing and JSON Binding for Java.')?html}">
  <link rel="stylesheet" href="/css/main.css">
  <link rel="icon" type="image/png" sizes="32x32" href="/img/favicon-32x32.png">
  <link rel="icon" type="image/png" sizes="16x16" href="/img/favicon-16x16.png">
  <link rel="shortcut icon" href="/favicon.ico">
</head>
<body<#if home> class="home"</#if>>
<a class="skip" href="#main">Skip to content</a>
<header class="site-header">
  <nav class="site-nav container" aria-label="Main">
    <a class="brand" href="/">
      <img src="/img/johnzon_logo.png" width="367" height="233" alt="Apache Johnzon">
    </a>
    <button class="search-open" aria-label="Search documentation" aria-keyshortcuts="/" aria-haspopup="dialog">
      <@icon "search"/><span>Search docs</span><kbd>/</kbd>
    </button>
    <button class="nav-toggle" aria-expanded="false" aria-controls="nav-links" aria-label="Menu"><@icon "menu"/></button>
    <ul class="nav-links" id="nav-links">
      <#list navigation as path, name>
      <li><a href="/${path}/"<#if uri?starts_with(path+"/")> aria-current="page"</#if>>${name}</a></li>
      </#list>
    </ul>
    <a class="github" href="https://github.com/apache/johnzon" aria-label="Apache Johnzon on GitHub"><@icon "github"/></a>
  </nav>
</header>
<dialog class="search-dialog" aria-label="Search documentation" data-index="/search.json">
  <div class="search-input">
    <@icon "search"/>
    <input autofocus type="text" inputmode="search" aria-label="Search documentation" placeholder="Search guides and properties" autocomplete="off" spellcheck="false">
    <button type="button" aria-label="Close search"><@icon "close"/></button>
  </div>
  <div class="results" aria-live="polite">
    <#list pages as page>
    <a href="/${page.uri?remove_ending('index.html')}"><strong>${page.title?html}</strong><span>${(page.description!'')?html}</span></a>
    </#list>
  </div>
</dialog>
<main id="main">
