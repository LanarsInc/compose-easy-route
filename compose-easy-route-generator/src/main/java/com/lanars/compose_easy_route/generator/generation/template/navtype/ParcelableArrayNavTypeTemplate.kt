package com.lanars.compose_easy_route.generator.generation.template.navtype

import com.lanars.compose_easy_route.generator.constants.Constants
import com.lanars.compose_easy_route.generator.model.GenericType

fun getParcelableArrayNavTypeTemplate(type: GenericType): String {
    return """
        import android.os.Bundle
        import androidx.navigation.NavBackStackEntry
        import ${Constants.BASE_PACKAGE_NAME}.navargs.NavigationType
        import ${Constants.BASE_PACKAGE_NAME}.navargs.privitives.DECODED_NULL
        import ${Constants.BASE_PACKAGE_NAME}.navargs.privitives.ENCODED_NULL
        import ${Constants.BASE_PACKAGE_NAME}.navargs.privitives.encodedComma
        import ${Constants.BASE_PACKAGE_NAME}.serializer.ParcelableNavTypeSerializer
        import ${Constants.BASE_PACKAGE_NAME}.serializer.utils.encodeForRoute
        import android.os.Parcelable
        import ${type.qualifiedName}
        
        @Suppress("UNCHECKED_CAST", "DEPRECATION")
        object ${type.simpleName}ArrayNavigationType : NavigationType<Array<${type.simpleName}>?>() {
        
            private val serializer = ParcelableNavTypeSerializer(${type.simpleName}::class.java)

            override fun get(bundle: Bundle, key: String): Array<${type.simpleName}>? {
                return bundle.getParcelableArray(key).as${type.simpleName}Array()
            }
        
            override fun parseValue(value: String): Array<${type.simpleName}>? {
                return when (value) {
                    DECODED_NULL -> null
                    "[]" -> emptyArray<${type.simpleName}>()
                    else -> {
                        val splits = value.subSequence(1, value.length - 1).split(encodedComma)
                        Array<${type.simpleName}>(splits.size) {
                            serializer.fromRouteString(splits[it]) as ${type.simpleName}
                        }
                    }
                }
            }
        
            override fun put(bundle: Bundle, key: String, value: Array<${type.simpleName}>?) {
                bundle.putParcelableArray(key, value)
            }
        
            override fun serializeValue(value: Array<${type.simpleName}>?): String {
                return if (value == null) {
                    ENCODED_NULL
                } else {
                    encodeForRoute(
                        "[" + value.joinToString(encodedComma) { serializer.toRouteString(it) } + "]"
                    )
                }
            }
        
            override fun get(navBackStackEntry: NavBackStackEntry, key: String): Array<${type.simpleName}>? {
                return navBackStackEntry.arguments?.getParcelableArray(key).as${type.simpleName}Array()
            }

            /**
             * A Parcel round trip erases the array's component type: Bundle.getParcelableArray
             * always hands back a plain Parcelable[], so casting it to Array<${type.simpleName}>
             * would throw ClassCastException. Copy element-wise into a real array instead.
             */
            private fun Array<out Parcelable>?.as${type.simpleName}Array(): Array<${type.simpleName}>? {
                if (this == null) return null
                return Array(size) { this[it] as ${type.simpleName} }
            }
        }
    """.trimIndent()
}
