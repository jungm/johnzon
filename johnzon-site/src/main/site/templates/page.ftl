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
<#macro toc>
<nav class="toc-links">
  <ul>
    <#list content.sections as section>
      <li class="level-${section.level}"><a href="#${section.id}">${section.title}</a></li>
    </#list>
  </ul>
</nav>
</#macro>
<#assign docs = uri?starts_with("docs/")>
<#if docs>
<div class="docs-grid container">
  <nav class="docs-nav" aria-label="Documentation">
    <p class="docs-nav-root">Documentation</p>
    <button class="docs-toggle" aria-expanded="false" aria-controls="docs-links">Browse documentation <@icon "menu"/></button>
    <ul id="docs-links">
      <#list guides as id, path>
        <li><a href="${root}/${path}"<#if uri == path> aria-current="page"</#if>><@icon id/> ${pagesByUri[path].title?html}</a></li>
        <#if uri == path && id != "guide" && id != "extras">
          <#assign artifact = "johnzon-" + id>
          <#assign nextPath = guides?values[id?index + 1]>
        </#if>
      </#list>
      <li class="docs-nav-ext"><a href="${javadoc?html}">Javadoc <@icon "external"/></a></li>
      <li class="section-menu"><details><summary>On this page</summary><@toc/></details></li>
    </ul>
  </nav>
</#if>
<template id="copy-control"><@copy/></template>
<article class="prose<#if !docs> page-single container</#if>">
  <h1>${content.title?html}</h1>
  <#if artifact??>
    <#assign dependency><dependency>
  <groupId>org.apache.johnzon</groupId>
  <artifactId>${artifact}</artifactId>
  <version>${config.release}</version>
</dependency></#assign>
    <p class="artifact-line"><code>org.apache.johnzon:${artifact}:${config.release}</code> <@copy dependency/></p>
  </#if>
  <#assign body = content.body>
  <#if uri == "docs/">
    <#assign setup><div class="setup"><#include "selector.ftl"><#include "examples.ftl"></div></#assign>
    <#assign versions><#include "versions.ftl"></#assign>
    <#assign body = body?replace("<!-- setup -->", setup)?replace("<!-- versions -->", versions)>
  <#elseif uri == "download/">
    <#include "release.ftl">
    <#assign current><@release (config.current)!''/></#assign>
    <#assign legacy><@release (config.legacy)!''/></#assign>
    <#assign body = body?replace("<!-- current -->", current)?replace("<!-- legacy -->", legacy)>
  </#if>
  ${body}
  <#if nextPath??>
    <p class="next-link"><a href="${root}/${nextPath}">${pagesByUri[nextPath].title?html} <@icon "arrow"/></a></p>
  </#if>
</article>
<#if docs>
  <aside class="section-links" aria-label="On this page">
    <strong>On this page</strong>
    <@toc/>
  </aside>
</div>
</#if>
