/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  The ASF licenses this file to You
 * under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.roller.weblogger.business.refactored.search;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * Value object representing the search index directory.
 * Eliminates Primitive Obsession for index directory path.
 * Provides validation and type safety.
 */
public class IndexDirectory {
    private final Path path;
    
    private IndexDirectory(Path path) {
        this.path = Objects.requireNonNull(path, "Index directory path cannot be null");
    }
    
    public static IndexDirectory of(String pathString) {
        if (pathString == null || pathString.trim().isEmpty()) {
            throw new IllegalArgumentException("Index directory path cannot be null or empty");
        }
        return new IndexDirectory(Paths.get(pathString));
    }
    
    public static IndexDirectory of(Path path) {
        return new IndexDirectory(path);
    }
    
    public Path getPath() {
        return path;
    }
    
    public String getPathString() {
        return path.toString();
    }
    
    public IndexDirectory resolve(String subPath) {
        return new IndexDirectory(path.resolve(subPath));
    }
    
    public boolean exists() {
        return path.toFile().exists();
    }
    
    public boolean isDirectory() {
        return path.toFile().isDirectory();
    }
    
    public void createIfNotExists() {
        if (!exists()) {
            path.toFile().mkdirs();
        }
    }
    
    @Override
    public String toString() {
        return path.toString();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IndexDirectory that = (IndexDirectory) o;
        return path.equals(that.path);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(path);
    }
}
