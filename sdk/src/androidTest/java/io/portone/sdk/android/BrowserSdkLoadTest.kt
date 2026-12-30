package io.portone.sdk.android

import android.app.Activity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.portone.sdk.android.payment.PaymentCallback
import io.portone.sdk.android.type.entity.Currency
import io.portone.sdk.android.type.entity.PaymentPayMethod
import io.portone.sdk.android.type.entity.PaymentUIType
import io.portone.sdk.android.type.request.LoadPaymentUIRequest
import io.portone.sdk.android.type.request.PaymentRequest
import io.portone.sdk.android.type.response.PaymentResponse
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class BrowserSdkLoadTest {
    @Test
    fun paymentWithoutBrowserSdk() = checkLoadFailure { view, callback ->
        view.requestPayment(
            PaymentRequest(
                storeId = "store", paymentId = "pay", orderName = "test",
                totalAmount = 1000, currency = Currency.KRW, payMethod = PaymentPayMethod.CARD
            ),
            callback
        )
    }

    @Test
    fun paymentUIWithoutBrowserSdk() = checkLoadFailure { view, callback ->
        view.loadPaymentUI(
            LoadPaymentUIRequest(
                storeId = "store", paymentId = "pay", orderName = "test",
                totalAmount = 1000, currency = Currency.KRW, channelKey = "channel",
                uiType = PaymentUIType.PAYPAL_SPB
            ),
            callback
        )
    }

    private fun checkLoadFailure(start: (PortOneWebView, PaymentCallback) -> Unit) {
        val failures = LinkedBlockingQueue<PaymentResponse>()
        val callback = object : PaymentCallback {
            override fun onSuccess(response: PaymentResponse) = error("Unexpected success")

            override fun onFail(response: PaymentResponse) {
                failures.add(response)
            }
        }
        ActivityScenario.launch(Activity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val view = PortOneWebView(activity)
                activity.setContentView(view)
                view.settings.blockNetworkLoads = true
                start(view, callback)
            }
            val result = failures.poll(15, TimeUnit.SECONDS)
                ?: error("Expected onFail when the CDN is blocked")
            assertEquals("BrowserSdkLoadFailed", result.code)
            assertEquals("PAYMENT", result.transactionType)
            assertEquals("pay", result.paymentId)
            assertEquals("", result.txId)
        }
    }
}
