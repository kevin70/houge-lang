package cool.houge.lang;

/*
 * Copyright 2011 Google Inc.
 * Copyright 2018 Andreas Schildbach
 *
 * From https://github.com/bitcoinj/bitcoinj/blob/master/base/src/main/java/org/bitcoinj/base/Base58.java
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import java.math.BigInteger;
import java.util.Arrays;
import lombok.experimental.UtilityClass;

/// 使用 Bitcoin 字母表的 Base58 编解码，不包含校验和，不适合大体积输入。
///
/// 编码会保留前导零字节，空输入对应空字符串；解码会拒绝 Bitcoin 字母表
/// 以外的字符。Base58 仅是一种可逆表示，不提供加密、签名或错误校验。
/// 需要不可预测随机标识时应使用加密安全的随机数生成方式。
@UtilityClass
public class Base58 {
    private static final char[] ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz".toCharArray();
    private static final char ENCODED_ZERO = ALPHABET[0];
    private static final int[] INDEXES = new int[128];

    static {
        Arrays.fill(INDEXES, -1);
        for (int i = 0; i < ALPHABET.length; i++) {
            INDEXES[ALPHABET[i]] = i;
        }
    }

    /// 将字节数组编码为 Base58，保留前导零字节。
    ///
    /// 每个前导零字节编码为字母表首字符 `1`；空数组编码为空字符串。
    /// 此方法内部复制输入数组，不修改调用方的数组。
    ///
    /// @param input 待编码的字节数组
    /// @return Base58 字符串
    public static String encode(byte[] input) {
        if (input.length == 0) {
            return "";
        }
        int zeros = 0;
        while (zeros < input.length && input[zeros] == 0) {
            ++zeros;
        }
        input = Arrays.copyOf(input, input.length);
        char[] encoded = new char[input.length * 2];
        int outputStart = encoded.length;
        for (int inputStart = zeros; inputStart < input.length; ) {
            encoded[--outputStart] = ALPHABET[divmod(input, inputStart, 256, 58)];
            if (input[inputStart] == 0) {
                ++inputStart;
            }
        }
        while (outputStart < encoded.length && encoded[outputStart] == ENCODED_ZERO) {
            ++outputStart;
        }
        while (--zeros >= 0) {
            encoded[--outputStart] = ENCODED_ZERO;
        }
        return new String(encoded, outputStart, encoded.length - outputStart);
    }

    /// 解码 Base58，拒绝 Bitcoin 字母表以外的字符。
    ///
    /// 每个前导 `1` 还原为一个零字节；空字符串解码为空数组。
    /// 因不带校验和，合法字符组成的错误字符串不一定会被识别为错误。
    ///
    /// @param input Base58 字符串
    /// @return 解码后的字节数组
    /// @throws IllegalArgumentException 包含非法字符
    public static byte[] decode(String input) {
        if (input.isEmpty()) {
            return new byte[0];
        }
        byte[] input58 = new byte[input.length()];
        for (int i = 0; i < input.length(); ++i) {
            char c = input.charAt(i);
            int digit = c < 128 ? INDEXES[c] : -1;
            if (digit < 0) {
                throw new IllegalArgumentException("Invalid character in Base58: 0x%04x".formatted((int) c));
            }
            input58[i] = (byte) digit;
        }
        int zeros = 0;
        while (zeros < input58.length && input58[zeros] == 0) {
            ++zeros;
        }
        byte[] decoded = new byte[input.length()];
        int outputStart = decoded.length;
        for (int inputStart = zeros; inputStart < input58.length; ) {
            decoded[--outputStart] = divmod(input58, inputStart, 58, 256);
            if (input58[inputStart] == 0) {
                ++inputStart;
            }
        }
        while (outputStart < decoded.length && decoded[outputStart] == 0) {
            ++outputStart;
        }
        return Arrays.copyOfRange(decoded, outputStart - zeros, decoded.length);
    }

    /// 将解码结果解释为非负整数。
    ///
    /// 原始字节数组中的前导零会在转换为整数时失去长度信息；
    /// 需要原样还原字节序列时应使用 `decode(String)`。
    ///
    /// @param input Base58 字符串
    /// @return 非负大整数
    public static BigInteger decodeToBigInteger(String input) {
        return new BigInteger(1, decode(input));
    }

    private static byte divmod(byte[] number, int firstDigit, int base, int divisor) {
        int remainder = 0;
        for (int i = firstDigit; i < number.length; i++) {
            int digit = number[i] & 0xff;
            int value = remainder * base + digit;
            number[i] = (byte) (value / divisor);
            remainder = value % divisor;
        }
        return (byte) remainder;
    }
}
