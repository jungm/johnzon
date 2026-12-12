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
<#assign home = true>
<#include "header.ftl">
<section class="intro">
  <div class="intro-title">
    <div class="currents" aria-hidden="true"><#include "currents.ftl"></div>
    <div class="container">
      <h1 aria-label="Java to JSON and back">Java
        <svg viewBox="0 0 124 86" fill="none" stroke-width="9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path stroke="#ffac68" d="M12 27h100L90 6"/>
          <path stroke="#56cdfd" d="M112 59H12l22 21"/>
        </svg>
        JSON</h1>
      <p>Apache Johnzon<sup>™</sup> implements Jakarta JSON Binding
        <a href="https://jakarta.ee/specifications/jsonb/3.0/">(JSON-B 3.0)</a>
        and JSON Processing <a href="https://jakarta.ee/specifications/jsonp/2.1/">(JSON-P 2.1)</a>.</p>
      <div class="intro-actions">
        <a class="btn" href="#quickstart">Get started <@icon "arrow"/></a>
        <a class="release" href="/download/"><@icon "download"/> Download<#if config.current?has_content> ${config.current}</#if></a>
      </div>
    </div>
  </div>
  <div class="container">
    <#include "binding.ftl">
  </div>
</section>
<div class="container handbook">
  <nav class="chapter-nav" aria-label="Johnzon reference">
    <a href="#quickstart">Installation</a>
    <a href="#modules">Modules</a>
    <a href="#versions">Compatibility</a>
    <a href="/apidocs/index.html">Javadoc <@icon "external"/></a>
  </nav>
  <div class="chapters">
    <section id="quickstart" class="setup">
      <h2>Installation</h2>
      <p>Choose an API and add the dependencies to your build.</p>
      <#include "selector.ftl">
      <#include "examples.ftl">
      <a class="more" href="/docs/">Read the setup guide <@icon "arrow"/></a>
    </section>
    <section id="modules">
      <h2>Modules</h2>
      <#include "modules.ftl">
    </section>
    <section id="versions">
      <h2>Version compatibility</h2>
      <#include "versions.ftl">
      <a class="more" href="/download/">Downloads and signatures <@icon "arrow"/></a>
    </section>
  </div>
</div>
</main>
<#include "footer.ftl">
