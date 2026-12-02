package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * Contact
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class Contact {

  private BigDecimal countryCode;

  private BigDecimal phone;

  public Contact() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public Contact(BigDecimal countryCode, BigDecimal phone) {
    this.countryCode = countryCode;
    this.phone = phone;
  }

  public Contact countryCode(BigDecimal countryCode) {
    this.countryCode = countryCode;
    return this;
  }

  /**
   * Country code
   * @return countryCode
  */
  @NotNull @Valid   @Schema(name = "countryCode", example = "1", description = "Country code", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("countryCode")
  public BigDecimal getCountryCode() {
    return countryCode;
  }

  public void setCountryCode(BigDecimal countryCode) {
    this.countryCode = countryCode;
  }

  public Contact phone(BigDecimal phone) {
    this.phone = phone;
    return this;
  }

  /**
   * Mobile Number
   * @return phone
  */
  @NotNull @Valid   @Schema(name = "phone", example = "1231231234", description = "Mobile Number", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("phone")
  public BigDecimal getPhone() {
    return phone;
  }

  public void setPhone(BigDecimal phone) {
    this.phone = phone;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Contact contact = (Contact) o;
    return Objects.equals(this.countryCode, contact.countryCode) &&
        Objects.equals(this.phone, contact.phone);
  }

  @Override
  public int hashCode() {
    return Objects.hash(countryCode, phone);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Contact {\n");
    sb.append("    countryCode: ").append(toIndentedString(countryCode)).append("\n");
    sb.append("    phone: ").append(toIndentedString(phone)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}

