package com.ringsizer.app.data.model

import com.google.gson.*
import java.lang.reflect.Type

class GoldPricesResponseDeserializer : JsonDeserializer<GoldPricesResponse> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): GoldPricesResponse {
        val jsonObject = json?.asJsonObject ?: throw JsonParseException("Invalid JSON")
        val success = jsonObject.get("success").asBoolean
        val dataElement = jsonObject.get("data")
        
        // Check if data is an array or object
        val parsedData: Any = when {
            dataElement.isJsonArray -> {
                // Parse as List<GoldPrice>
                val gson = Gson()
                val listType = object : com.google.gson.reflect.TypeToken<List<GoldPrice>>() {}.type
                val prices: List<GoldPrice> = gson.fromJson(dataElement, listType)
                // Ensure we return a proper list
                prices.ifEmpty { emptyList() }
            }
            dataElement.isJsonObject -> {
                // Parse as Map<String, List<GoldPrice>>
                val gson = Gson()
                val mapType = object : com.google.gson.reflect.TypeToken<Map<String, List<GoldPrice>>>() {}.type
                val map: Map<String, List<GoldPrice>> = gson.fromJson(dataElement, mapType)
                // Ensure each list in the map is properly deserialized
                map.mapValues { (_, list) ->
                    list.map { price ->
                        // Re-deserialize to ensure proper type
                        val jsonStr = gson.toJson(price)
                        gson.fromJson(jsonStr, GoldPrice::class.java)
                    }
                }
            }
            else -> emptyList<GoldPrice>()
        }
        
        return GoldPricesResponse(success, parsedData)
    }
}

