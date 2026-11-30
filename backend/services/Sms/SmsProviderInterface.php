<?php
/**
 * SMS Provider Interface
 * Allows swapping between Fast2SMS, Twilio, MSG91, or Dev logger.
 */

interface SmsProviderInterface {
    /**
     * Send OTP SMS to an E.164 formatted phone number.
     *
     * @param string $e164Phone e.g. "+919043738837"
     * @param string $otp 6-digit OTP string
     * @return array{success: bool, error: string|null, provider: string}
     */
    public function sendOtp(string $e164Phone, string $otp): array;
}

