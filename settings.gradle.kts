/*
 * Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation (version 3 only).
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

// Fork（forg 分支）：不使用上游 lock 的源码补丁与本地 Haxe 生成流程，org.tiqian 依赖
// 直接取 Central snapshot 仓的官方发布制品（合并 dfd19a1f 之前的行为）。
// gradle/upstream-sources.lock.json、gradle/upstream-patches/ 与 gradle/prepare-upstream-sources.py
// 保留在仓库但不参与构建；需要恢复补丁模式时参照上游 settings.gradle.kts 历史恢复本段。

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        exclusiveContent {
            forRepository {
                ivy("https://github.com/WebAssembly/binaryen/releases/download") {
                    name = "Binaryen distributions"
                    patternLayout { artifact("version_[revision]/binaryen-version_[revision]-[classifier].[ext]") }
                    metadataSources { artifact() }
                }
            }
            filter { includeModule("com.github.webassembly", "binaryen") }
        }
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            content { includeGroup("org.tiqian") }
            mavenContent { snapshotsOnly() }
        }
        mavenCentral()
        maven("https://www.jitpack.io") {
            content {
                excludeModuleByRegex(Regex.escape("top.yukonga.miuix.kmp"), "miuix-icons(-.*)?")
            }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Zhihu"
include(":app")
include(":desktopApp")
include(":webApp")
if (System.getProperty("os.name").lowercase().contains("mac")) {
    include(":macosApp")
    include(":macosUiDebug")
}
include(":sentence_embeddings")
include(":shared")
include(":shared-core")
include(":shared-domain")
include(":shared-editor")
include(":shared-reading")
include(":shared-design-system")
include(":shared-ui-components")
include(":shared-ui-base")
include(":shared-feature-feed")
include(":shared-feature-settings")
include(":shared-feature-content")
include(":shared-feature-comments")
include(":shared-local-db")
include(":shared-storage-api")
include(":shared-runtime")
include(":shared-export")
