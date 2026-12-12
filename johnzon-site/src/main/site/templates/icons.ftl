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
<#macro icon name>
<svg class="icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
  <#if name == "arrow"><path d="M4 12h16m-7-7 7 7-7 7"/>
  <#elseif name == "external"><path d="M6 18 18 6M6 6h12v12"/>
  <#elseif name == "download"><path d="M12 3v12m-5-5 5 5 5-5M4 15v4a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1v-4"/>
  <#elseif name == "copy"><rect x="8" y="8" width="12" height="13" rx="2"/><path d="M15 5V4a1 1 0 0 0-1-1H5a2 2 0 0 0-2 2v10a1 1 0 0 0 1 1h1"/>
  <#elseif name == "guide"><path d="M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14"/>
  <#elseif name == "mapper"><path d="m3 7 9-5 9 5-9 5zM3 12l9 5 9-5M3 17l9 5 9-5"/>
  <#elseif name == "jaxrs"><path d="M3 7h17l-4-4M21 17H4l4 4"/>
  <#elseif name == "websocket"><path d="M2 12h5l3-9 4 18 3-9h5"/>
  <#elseif name == "extras"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><path d="M14 17.5h7M17.5 14v7"/>
  <#elseif name == "code"><path d="m7 7-5 5 5 5M17 7l5 5-5 5M14 4l-4 16"/>
  <#elseif name == "search"><circle cx="10.5" cy="10.5" r="7"/><path d="m16 16 5 5"/>
  <#elseif name == "close"><path d="m5 5 14 14m0-14L5 19"/>
  <#elseif name == "menu"><path d="M3 5h18M3 12h18M3 19h18"/>
  <#elseif name == "jsonb"><path d="M9 3H8a2 2 0 0 0-2 2v4a3 3 0 0 1-3 3 3 3 0 0 1 3 3v4a2 2 0 0 0 2 2h1m6-18h1a2 2 0 0 1 2 2v4a3 3 0 0 0 3 3 3 3 0 0 0-3 3v4a2 2 0 0 1-2 2h-1"/>
  <#elseif name == "core"><path d="M3 6h9m4 0h5M3 12h3m4 0h11M3 18h11m4 0h3"/>
  <#elseif name == "github"><path stroke="none" fill="currentColor" d="M12 .7a11.6 11.6 0 0 0-3.66 22.61c.58.1.79-.25.79-.56v-2.16c-3.23.7-3.91-1.37-3.91-1.37-.52-1.34-1.29-1.7-1.29-1.7-1.05-.72.08-.71.08-.71 1.16.08 1.77 1.19 1.77 1.19 1.04 1.77 2.71 1.26 3.38.96.1-.75.4-1.26.74-1.55-2.58-.3-5.29-1.29-5.29-5.74 0-1.27.45-2.3 1.19-3.12-.12-.29-.52-1.47.11-3.07 0 0 .98-.31 3.19 1.19a11 11 0 0 1 5.81 0c2.21-1.5 3.18-1.19 3.18-1.19.64 1.6.24 2.78.12 3.07.74.82 1.19 1.85 1.19 3.12 0 4.46-2.72 5.44-5.31 5.73.42.36.79 1.07.79 2.16v3.19c0 .31.21.67.8.56A11.6 11.6 0 0 0 12 .7Z"/>
  </#if>
</svg>
</#macro>

<#macro copy dependency="">
<button type="button" class="copy-btn"<#if dependency?has_content> data-copy="${dependency?html}"</#if>>
  <@icon "copy"/><span aria-live="polite"><#if dependency?has_content>Copy Maven dependency<#else>Copy</#if></span>
</button>
</#macro>
