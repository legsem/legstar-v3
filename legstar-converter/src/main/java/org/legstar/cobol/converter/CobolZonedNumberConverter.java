package org.legstar.cobol.converter;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

import org.legstar.cobol.utils.BytesLenUtils;

/**
 * Converts between a Cobol zoned decimal and a java number or String.
 */
public class CobolZonedNumberConverter {

	private final int hostMinusSign;

	private final int hostPlusSign;

	private final int hostSpaceCharCode;

	private final int positiveSignNibbleValue;

	private final int negativeSignNibbleValue;

	private final int unspecifiedSignNibbleValue;

	/**
	 * Build a Cobol zoned converter.
	 * 
	 * @param hostMinusSign              the minus sign Cobol character encoding
	 * @param hostPlusSign               the plus sign Cobol character encoding
	 * @param hostSpaceCharCode          the plus space Cobol character encoding
	 * @param positiveSignNibbleValue    positive sign nibble value
	 * @param negativeSignNibbleValue    negative sign nibble value
	 * @param unspecifiedSignNibbleValue unspecified sign nibble value
	 */
	public CobolZonedNumberConverter(int hostMinusSign, int hostPlusSign, int hostSpaceCharCode,
			int positiveSignNibbleValue, int negativeSignNibbleValue, int unspecifiedSignNibbleValue) {
		this.hostMinusSign = hostMinusSign;
		this.hostPlusSign = hostPlusSign;
		this.hostSpaceCharCode = hostSpaceCharCode;
		this.positiveSignNibbleValue = positiveSignNibbleValue;
		this.negativeSignNibbleValue = negativeSignNibbleValue;
		this.unspecifiedSignNibbleValue = unspecifiedSignNibbleValue;
	}

	/**
	 * Convert a COBOL zoned decimal.
	 * 
	 * @param <T>            the target java type
	 * @param is             the Cobol input data
	 * @param totalDigits    the total number of digits
	 * @param fractionDigits the number of fraction digits
	 * @param signLeading    whether the sign is leading (trailing otherwise)
	 * @param signSeparate   whether the sign is separate (overpunched otherwise)
	 * @param targetClass    the target java class
	 * @return the converted java value
	 */
	@SuppressWarnings(value = "unchecked")
	public <T> T toJava(InputStream is, int totalDigits, int fractionDigits, boolean signLeading, boolean signSeparate,
			Class<T> targetClass) {
		if (targetClass.equals(String.class)) {
			return (T) toString(is, totalDigits, fractionDigits, signLeading, signSeparate);
		} else if (targetClass.equals(BigDecimal.class)) {
			return (T) toBigDecimal(is, totalDigits, fractionDigits, signLeading, signSeparate);
		} else if (targetClass.equals(Integer.class)) {
			return (T) toInteger(is, totalDigits, signLeading, signSeparate);
		} else if (targetClass.equals(Long.class)) {
			return (T) toLong(is, totalDigits, signLeading, signSeparate);
		} else if (targetClass.equals(BigInteger.class)) {
			return (T) toBigInteger(is, totalDigits, signLeading, signSeparate);
		} else {
			throw new CobolPrimitiveConverterException("Unsupported target class " + targetClass);
		}
	}

	/**
	 * Convert to a BigDecimal and then get the plain string value from that.
	 * 
	 * @param is             host bytes to convert
	 * @param totalDigits    total number of digits (including fraction digits)
	 * @param fractionDigits the number of fraction digits
	 * @param signLeading    whether the sign is leading (trailing otherwise)
	 * @param signSeparate   whether the sign is separate (overpunched otherwise)
	 * @return a string representation of the decimal
	 */
	public String toString(InputStream is, int totalDigits, int fractionDigits, boolean signLeading,
			boolean signSeparate) {
		BigDecimal dec = toBigDecimal(is, totalDigits, fractionDigits, signLeading, signSeparate);
		return dec == null ? null : dec.toPlainString();
	}

	/**
	 * Convert to a BigDecimal.
	 * 
	 * @param is             host bytes to convert
	 * @param totalDigits    total number of digits (including fraction digits)
	 * @param fractionDigits scale
	 * @param signLeading    true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate   true if sign is separate (otherwise it is overpunched
	 *                       as the high nibble of the leading or trailing byte)
	 * @return a BigDecimal
	 */
	public BigDecimal toBigDecimal(InputStream is, int totalDigits, int fractionDigits, boolean signLeading,
			boolean signSeparate) {
		String unscaledString = toUnscaledString(is, totalDigits, signLeading, signSeparate);
		return new BigDecimal(unscaledString).scaleByPowerOfTen(-fractionDigits);
	}

	/**
	 * Convert to a Integer.
	 * 
	 * @param is           host bytes to convert
	 * @param totalDigits  total number of digits (including fraction digits)
	 * @param signLeading  true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate true if sign is separate (otherwise it is overpunched as
	 *                     the high nibble of the leading or trailing byte)
	 * @return an Integer
	 */
	public Integer toInteger(InputStream is, int totalDigits, boolean signLeading, boolean signSeparate) {
		String unscaledString = toUnscaledString(is, totalDigits, signLeading, signSeparate);
		return Integer.valueOf(unscaledString);
	}

	/**
	 * Convert to a Long.
	 * 
	 * @param is           host bytes to convert
	 * @param totalDigits  total number of digits (including fraction digits)
	 * @param signLeading  true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate true if sign is separate (otherwise it is overpunched as
	 *                     the high nibble of the leading or trailing byte)
	 * @return a Long
	 */
	public Long toLong(InputStream is, int totalDigits, boolean signLeading, boolean signSeparate) {
		String unscaledString = toUnscaledString(is, totalDigits, signLeading, signSeparate);
		return Long.valueOf(unscaledString);
	}

	/**
	 * Convert to a BigInteger.
	 * 
	 * @param is           host bytes to convert
	 * @param totalDigits  total number of digits (including fraction digits)
	 * @param signLeading  true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate true if sign is separate (otherwise it is overpunched as
	 *                     the high nibble of the leading or trailing byte)
	 * @return a BigInteger
	 */
	public BigInteger toBigInteger(InputStream is, int totalDigits, boolean signLeading, boolean signSeparate) {
		String unscaledString = toUnscaledString(is, totalDigits, signLeading, signSeparate);
		return new BigInteger(unscaledString);
	}

	/**
	 * Convert Zoned decimal to an unscaled string.
	 * <p>
	 * Zoned decimals have one byte per digit plus one more byte if the sign is
	 * separate.
	 * <p>
	 * Each byte's low nibble (rightmost 4 bits) gives the actual numerical digit.
	 * <p>
	 * When sign is not separate, the leading or trailing byte has high nibble
	 * (leftmost 4 bits) that indicates the signum.
	 * 
	 * @param is           host bytes to convert
	 * @param totalDigits  total number of digits (including fraction digits)
	 * @param signLeading  true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate true if sign is separate (otherwise it is overpunched as
	 *                     the high nibble of the leading or trailing byte)
	 * @return an unscaled String
	 */
	private String toUnscaledString(InputStream is, int totalDigits, boolean signLeading, boolean signSeparate) {
		try {
			StringBuilder sb = new StringBuilder();
			int signum = 0;
			int bytesLen = BytesLenUtils.zonedDecimalByteLen(totalDigits, signSeparate);

			for (int i = 0; i < bytesLen; i++) {
				int c = is.read();
				if (c == -1) {
					throw new CobolPrimitiveConverterEOFException();
				}
				if ((i == 0 && signLeading) || (i == (bytesLen - 1) && !signLeading)) {
					if (signSeparate) {
						signum = c == hostMinusSign ? -1 : 1;
						continue;
					} else {
						signum = overpunchedSignum((byte) c);
					}
				}
				int ln = c & 0x0f;
				if (ln < 0 || ln > 9) {
					ln = 0;
				}
				sb.append(ln);
			}

			if (sb.isEmpty()) {
				return "0";
			}
			sb.insert(0, signum == -1 ? "-" : "");
			return sb.toString();
		} catch (IOException | NumberFormatException e) {
			throw new CobolPrimitiveConverterException(e);
		}
	}

	/**
	 * Convert a java decimal to a COBOL zoned decimal (PIC 9 without editing)
	 * 
	 * @param decimal        the java decimal value
	 * @param signed         is the zoned decimal signed
	 * @param totalDigits    total number of digits (including fraction digits)
	 * @param fractionDigits scale
	 * @param signLeading    true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate   true if sign is separate (otherwise it is overpunched
	 *                       as the high nibble of the leading or trailing byte)
	 * @param blankWhenZero  true if all zeroes should be replaced with spaces
	 * @return a COBOL zoned decimal
	 */
	public byte[] toCobol(BigDecimal decimal, boolean signed, int totalDigits, int fractionDigits, boolean signLeading,
			boolean signSeparate, boolean blankWhenZero) {
		String absString = decimal.setScale(fractionDigits, RoundingMode.DOWN).unscaledValue().abs().toString();
		return toUnscaledCobol(absString, decimal.signum() == -1, signed, totalDigits, signLeading, signSeparate,
				blankWhenZero);
	}

	/**
	 * Convert a java integer to a COBOL zoned decimal (PIC 9 without editing)
	 * 
	 * @param integer       the java integer value
	 * @param signed        is the zoned decimal signed
	 * @param totalDigits   total number of digits (including fraction digits)
	 * @param signLeading   true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate  true if sign is separate (otherwise it is overpunched as
	 *                      the high nibble of the leading or trailing byte)
	 * @param blankWhenZero true if all zeroes should be replaced with spaces
	 * @return a COBOL zoned decimal
	 */
	public byte[] toCobol(Integer integer, boolean signed, int totalDigits, boolean signLeading, boolean signSeparate,
			boolean blankWhenZero) {
		boolean negative = integer < 0;
		String absString = Integer.toString(Math.abs(integer));
		return toUnscaledCobol(absString, negative, signed, totalDigits, signLeading, signSeparate, blankWhenZero);
	}

	/**
	 * Convert a java long to a COBOL zoned decimal (PIC 9 without editing)
	 * 
	 * @param llong         the java long value
	 * @param signed        is the zoned decimal signed
	 * @param totalDigits   total number of digits (including fraction digits)
	 * @param signLeading   true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate  true if sign is separate (otherwise it is overpunched as
	 *                      the high nibble of the leading or trailing byte)
	 * @param blankWhenZero true if all zeroes should be replaced with spaces
	 * @return a COBOL zoned decimal
	 */
	public byte[] toCobol(Long llong, boolean signed, int totalDigits, boolean signLeading, boolean signSeparate,
			boolean blankWhenZero) {
		boolean negative = llong < 0;
		String absString = Long.toString(Math.abs(llong));
		return toUnscaledCobol(absString, negative, signed, totalDigits, signLeading, signSeparate, blankWhenZero);
	}

	/**
	 * Convert a java BigInteger to a COBOL zoned decimal (PIC 9 without editing)
	 * 
	 * @param biginteger    the java big integer value
	 * @param signed        is the zoned decimal signed
	 * @param totalDigits   total number of digits (including fraction digits)
	 * @param signLeading   true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate  true if sign is separate (otherwise it is overpunched as
	 *                      the high nibble of the leading or trailing byte)
	 * @param blankWhenZero true if all zeroes should be replaced with spaces
	 * @return a COBOL zoned decimal
	 */
	public byte[] toCobol(BigInteger biginteger, boolean signed, int totalDigits, boolean signLeading,
			boolean signSeparate, boolean blankWhenZero) {
		boolean negative = biginteger.signum() == -1;
		String absString = biginteger.abs().toString();
		return toUnscaledCobol(absString, negative, signed, totalDigits, signLeading, signSeparate, blankWhenZero);
	}

	/**
	 * Convert a java number to a COBOL zoned decimal (PIC 9 without editing)
	 * <p>
	 * Each digit from the java number becomes a COBOL digit.
	 * <p>
	 * The sign can be separate or overpunched. Furthermore the sign can be leading
	 * or trailing.
	 * <p>
	 * The low nibble of a java digit (in ASCII) is the same as the low nibble of
	 * the COBOL digit (in EBCDIC).
	 * <p>
	 * The high nibble is different though. In COBOL it is either F or C/D for
	 * overpunched signs (affects first or last byte when sign is not separate)
	 * <p>
	 * If there are not enough digits in the java decimal we left pad with zeroes.
	 * <p>
	 * If there are more digits in the java decimal then expected by COBOL, we
	 * silently truncate the most significant digits.
	 * <p>
	 * Decimal separators are not materialized for zoned decimals.
	 * 
	 * @param absString      the java absolute number value (unsigned)
	 * @param negative       true if number is negative
	 * @param signed         is the zoned decimal signed
	 * @param totalDigits    total number of digits (including fraction digits)
	 * @param fractionDigits scale
	 * @param signLeading    true if sign is leading (otherwise sign is trailing)
	 * @param signSeparate   true if sign is separate (otherwise it is overpunched
	 *                       as the high nibble of the leading or trailing byte)
	 * @param blankWhenZero  true if all zeroes should be replaced with spaces
	 * @return a COBOL zoned decimal
	 */
	private byte[] toUnscaledCobol(String absString, boolean negative, boolean signed, int totalDigits,
			boolean signLeading, boolean signSeparate, boolean blankWhenZero) {

		int bytesLen = BytesLenUtils.zonedDecimalByteLen(totalDigits, signSeparate);
		byte[] buffer = new byte[bytesLen];

		if (blankWhenZero && absString == "0") {
			for (int i = 0; i < bytesLen; i++) {
				buffer[i] = (byte) hostSpaceCharCode;
			}
			return buffer;
		}

		if (absString.length() < totalDigits) {
			absString = "0".repeat(totalDigits - absString.length()) + absString;
		} else if (absString.length() > totalDigits) {
			absString = absString.substring(absString.length() - totalDigits);
		}

		int hostSign = negative ? hostMinusSign : hostPlusSign;
		int signNibble = negative ? negativeSignNibbleValue
				: (signed ? positiveSignNibbleValue : unspecifiedSignNibbleValue);

		int j = bytesLen - 1;
		if (signSeparate && !signLeading) {
			buffer[j] = (byte) hostSign;
			j--;
		}
		for (int i = absString.length() - 1; i >= 0; i--) {
			int highNibble = !signSeparate && ((i == absString.length() - 1 && !signLeading) || (i == 0 && signLeading))
					? signNibble
					: unspecifiedSignNibbleValue;
			buffer[j] = (byte) (highNibble << 4 | absString.charAt(i) & 0x0f);
			j--;
		}
		if (signSeparate && signLeading) {
			buffer[j] = (byte) hostSign;
			j--;
		}
		return buffer;
	}

	/**
	 * When sign is overpunched, it occupies the highest nibble of the byte.
	 * <p>
	 * For example: -1234 is stored as F1F2F3D4 when sign is trailing and not
	 * separate
	 * 
	 * @param b the byte to check for sign nibble
	 * @return -1 if sign is negative, 1 otherwise
	 */
	private int overpunchedSignum(byte b) {
		int hn = (b >> 4) & 0x0f;
		if (hn == positiveSignNibbleValue || hn == negativeSignNibbleValue) {
			return hn == negativeSignNibbleValue ? -1 : 1;
		} else {
			return 0;
		}
	}

}
