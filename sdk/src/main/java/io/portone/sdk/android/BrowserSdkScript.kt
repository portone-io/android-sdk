package io.portone.sdk.android

import io.portone.sdk.android.type.entity.TransactionType

internal fun browserSdkScript(
    requestJson: String,
    transactionType: TransactionType,
    invoke: String,
    onFail: String
): String = """
    (function () {
        const request = $requestJson;
        request.redirectUrl = "${PortOne.REDIRECT_URL}";
        function fail(error) {
            $onFail;
        }
        if (!window.PortOne) {
            fail({
                transactionType: "${transactionType.name}",
                txId: "",
                identityVerificationTxId: "",
                billingKey: "",
                pgCode: null,
                pgMessage: null,
                paymentId: request.paymentId,
                identityVerificationId: request.identityVerificationId,
                code: "BrowserSdkLoadFailed",
                message: "포트원 브라우저 SDK를 불러오지 못했습니다."
            });
            return;
        }
        $invoke.catch(fail);
    })();
""".trimIndent()
