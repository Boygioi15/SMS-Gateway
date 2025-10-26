package com.example.minismsgateway

import android.telephony.SmsManager
import android.util.Log
import fi.iki.elonen.NanoHTTPD

class LocalHttpServer(port: Int = 8080) : NanoHTTPD(port) {

    override fun serve(session: IHTTPSession): Response {
        Log.d("HTTPServer", "Incoming request: ${session.method} ${session.uri}")

        val uri = session.uri
        if (uri == "/send" && session.method == Method.POST) {
            val files = HashMap<String, String>()
            val params = HashMap<String, String>()

            try {
                session.parseBody(files)
                params.putAll(session.parameters.mapValues { it.value.joinToString() })
            } catch (e: Exception) {
                Log.e("HTTPServer", "parseBody error: ${e.message}")
                return newFixedLengthResponse("Body parse error: ${e.message}")
            }

            Log.d("HTTPServer", "Parameters: $params")

            val to = params["to"]
            val msg = params["msg"]

            if (to == null || msg == null) {
                Log.e("HTTPServer", "Missing parameters: $params")
                return newFixedLengthResponse("Missing 'to' or 'msg'")
            }

            return try {
                SmsManager.getDefault().sendTextMessage(to, null, msg, null, null)
                sentLogs.add("HTTP -> To: $to | $msg")
                Log.i("HTTPServer", "SMS sent successfully to $to")
                newFixedLengthResponse("Sent to $to")
            } catch (e: Exception) {
                Log.e("HTTPServer", "Send failed: ${e.message}")
                newFixedLengthResponse("Error: ${e.message}")
            }
        }

        return newFixedLengthResponse("MiniSMSGateway is running.")
    }
}
