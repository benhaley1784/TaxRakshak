/**
 * Custom validation annotations and validators for Indian-specific formats
 * 
 * <h2>Available Validators:</h2>
 * <ul>
 *   <li>{@link com.tax.rakshak.validation.ValidPhoneIndian} - Indian mobile numbers (10 digits, starts with 6-9)</li>
 *   <li>{@link com.tax.rakshak.validation.ValidPAN} - PAN card number (AAAAA9999A format)</li>
 *   <li>{@link com.tax.rakshak.validation.ValidAadhar} - Aadhaar number (12 digits with Verhoeff checksum)</li>
 *   <li>{@link com.tax.rakshak.validation.ValidGSTIN} - GSTIN number (15 characters)</li>
 * </ul>
 * 
 * <h2>Usage Example:</h2>
 * <pre>
 * public class UserDto {
 *     {@literal @}ValidPhoneIndian
 *     private String mobileNumber;
 *     
 *     {@literal @}ValidPAN
 *     private String panNumber;
 *     
 *     {@literal @}ValidAadhar(allowNull = true)
 *     private String aadharNumber;
 *     
 *     {@literal @}ValidGSTIN(allowNull = true)
 *     private String gstin;
 * }
 * </pre>
 * 
 * @author TaxRakshak Team
 * @version 1.0
 */
package com.tax.rakshak.validation;

