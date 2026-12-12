#!/usr/bin/env bash
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#   http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.

set -euo pipefail

# A Git tag may still be under vote. Only publish versions available for download.
base=https://downloads.apache.org/johnzon
versions=$(curl -fsSL --retry 3 --max-time 30 "$base/" |
  sed -nE 's|.*href="johnzon-([12]\.[0-9]+\.[0-9]+)/".*|\1|p' |
  sort -t. -k1,1nr -k2,2nr -k3,3nr)
current=$(awk -F. '$1 == 2 { print; exit }' <<< "$versions")
legacy=$(awk -F. '$1 == 1 { print; exit }' <<< "$versions")
if [[ -z "$current" || -z "$legacy" ]]; then
  echo "Missing a published 2.x or 1.x release in $base/" >&2
  exit 1
fi

for version in "$current" "$legacy"; do
  listing=$(curl -fsSL --retry 3 --max-time 30 "$base/johnzon-$version/")
  for file in "apache-johnzon-$version-bin.zip" "johnzon-$version-source-release.zip"; do
    for suffix in '' .asc .sha512; do
      if [[ "$listing" != *"href=\"$file$suffix\""* ]]; then
        echo "Missing $file$suffix in $base/johnzon-$version/" >&2
        exit 1
      fi
    done
  done
done
echo "$current $legacy"
