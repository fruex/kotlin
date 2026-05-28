import java.security.KeyFactory
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.*

fun signText(plainText: String, privateKeyBytes: ByteArray): String {
    val privateKeySpec = PKCS8EncodedKeySpec(privateKeyBytes)
    val keyFactory = KeyFactory.getInstance("DSA")
    val privateKey: PrivateKey = keyFactory.generatePrivate(privateKeySpec)
    val signature = Signature.getInstance("SHA256withDSA")
    signature.initSign(privateKey)
    signature.update(plainText.toByteArray())
    val signedBytes = signature.sign()
    return Base64.getEncoder().encodeToString(signedBytes)
}