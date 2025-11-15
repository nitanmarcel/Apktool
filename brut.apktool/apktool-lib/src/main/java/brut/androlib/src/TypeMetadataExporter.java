/*
 *  Copyright (C) 2010 Ryszard Wiśniewski <brut.alll@gmail.com>
 *  Copyright (C) 2010 Connor Tumbleson <connor.tumbleson@gmail.com>
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package brut.androlib.src;

import brut.yaml.YamlWriter;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodParameter;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TypeMetadataExporter {

    public static void export(DexFile dexFile, File outDir, String dexName) throws IOException {
        String baseName = dexName.replace(".dex", "");
        File outputFile = new File(outDir, ".apktool-types-" + baseName + ".yml");

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {

            writer.write("version: '1.0'\n");
            writer.write("classes:\n");

            for (ClassDef classDef : dexFile.getClasses()) {
                writeClass(writer, classDef);
            }
        }
    }

    private static void writeClass(BufferedWriter writer, ClassDef classDef) throws IOException {
        writer.write("- type: ");
        writer.write(escapeYaml(classDef.getType()));
        writer.write("\n");

        writer.write("  superClass: ");
        writer.write(escapeYaml(classDef.getSuperclass()));
        writer.write("\n");

        List<String> interfaces = new ArrayList<>(classDef.getInterfaces());
        if (!interfaces.isEmpty()) {
            writer.write("  interfaces:\n");
            for (String iface : interfaces) {
                writer.write("  - ");
                writer.write(escapeYaml(iface));
                writer.write("\n");
            }
        }

        Iterable<? extends Method> methods = classDef.getMethods();
        boolean hasMethods = methods.iterator().hasNext();
        if (hasMethods) {
            writer.write("  methods:\n");
            for (Method method : methods) {
                writeMethod(writer, method);
            }
        }

        Iterable<? extends Field> fields = classDef.getFields();
        boolean hasFields = fields.iterator().hasNext();
        if (hasFields) {
            writer.write("  fields:\n");
            for (Field field : fields) {
                writeField(writer, field);
            }
        }
    }

    private static void writeMethod(BufferedWriter writer, Method method) throws IOException {
        writer.write("  - name: ");
        writer.write(escapeYaml(method.getName()));
        writer.write("\n");

        writer.write("    descriptor: ");
        writer.write(escapeYaml(getMethodDescriptor(method)));
        writer.write("\n");

        writer.write("    isStatic: ");
        writer.write(Boolean.toString(isStatic(method.getAccessFlags())));
        writer.write("\n");
    }

    private static void writeField(BufferedWriter writer, Field field) throws IOException {
        writer.write("  - name: ");
        writer.write(escapeYaml(field.getName()));
        writer.write("\n");

        writer.write("    type: ");
        writer.write(escapeYaml(field.getType()));
        writer.write("\n");

        writer.write("    isStatic: ");
        writer.write(Boolean.toString(isStatic(field.getAccessFlags())));
        writer.write("\n");
    }

    private static String escapeYaml(String value) {
        if (value == null) {
            return "null";
        }
        return YamlWriter.escape(value);
    }

    private static String getMethodDescriptor(Method method) {
        StringBuilder descriptor = new StringBuilder("(");
        for (MethodParameter param : method.getParameters()) {
            descriptor.append(param.getType());
        }
        descriptor.append(")");
        descriptor.append(method.getReturnType());
        return descriptor.toString();
    }

    private static boolean isStatic(int accessFlags) {
        return (accessFlags & 0x0008) != 0;    }
}
