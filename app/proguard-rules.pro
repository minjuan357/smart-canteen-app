# 保留 Gson 序列化的数据类字段（如后续开启 minify 需要）
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn com.squareup.okhttp3.**
-keep class com.smartcanteen.app.core.model.** { *; }
