package selfmc.cloud;

import selfmc.util.FileUtil;
import selfmc.util.OsUtil;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public final class E2E {
    private E2E() {}

    public static class KeyPairBundle {
        public final String publicB64;
        public final String privateB64;
        public KeyPairBundle(String publicB64, String privateB64) { this.publicB64 = publicB64; this.privateB64 = privateB64; }
    }

    public static Path keyDir(String uid) {
        String safe = uid == null ? "unknown" : uid.replaceAll("[^A-Za-z0-9_-]", "_");
        return OsUtil.getAppDir().resolve("e2e").resolve(safe);
    }

    public static KeyPairBundle loadOrCreate(String uid) throws Exception {
        Path dir = keyDir(uid);
        Path pub = dir.resolve("pub.b64");
        Path priv = dir.resolve("priv.b64");
        if (Files.exists(pub) && Files.exists(priv)) {
            return new KeyPairBundle(Files.readString(pub).trim(), Files.readString(priv).trim());
        }
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
        kpg.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair kp = kpg.generateKeyPair();
        String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
        String privB64 = Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded());
        FileUtil.ensureDir(dir);
        Files.writeString(pub, pubB64);
        Files.writeString(priv, privB64);
        try {
            // best-effort permissions on linux
            dir.toFile().setReadable(true, true);
            dir.toFile().setWritable(true, true);
        } catch (Exception ignored) {}
        return new KeyPairBundle(pubB64, privB64);
    }

    public static String encrypt(String myUid, String myPrivB64, String peerPubB64, String plainText) throws Exception {
        byte[] key = deriveSharedKey(myUid, myPrivB64, peerPubB64);
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        byte[] ct = c.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(iv) + ":" + Base64.getEncoder().encodeToString(ct);
    }

    public static String decrypt(String myUid, String myPrivB64, String peerPubB64, String payload) throws Exception {
        int sep = payload.indexOf(':');
        if (sep <= 0) throw new IllegalArgumentException("Bad payload");
        byte[] iv = Base64.getDecoder().decode(payload.substring(0, sep));
        byte[] ct = Base64.getDecoder().decode(payload.substring(sep + 1));
        byte[] key = deriveSharedKey(myUid, myPrivB64, peerPubB64);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        byte[] plain = c.doFinal(ct);
        return new String(plain, StandardCharsets.UTF_8);
    }

    private static byte[] deriveSharedKey(String myUid, String myPrivB64, String peerPubB64) throws Exception {
        PrivateKey myPriv = KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(myPrivB64)));
        PublicKey peerPub = KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(peerPubB64)));
        KeyAgreement ka = KeyAgreement.getInstance("ECDH");
        ka.init(myPriv);
        ka.doPhase(peerPub, true);
        byte[] secret = ka.generateSecret();
        // Simple KDF: SHA-256(secret) -> 32 bytes (AES-256 key)
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(secret);
        // include a fixed context to avoid accidental cross-protocol reuse
        md.update("SelfMC-E2E-v1".getBytes(StandardCharsets.UTF_8));
        return md.digest();
    }
}
