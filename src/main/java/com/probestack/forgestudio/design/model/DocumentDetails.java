package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocumentDetails
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocumentDetails {

  private String identifyingNumber;

  private String issuer;

  private String issuedDate;

  private String expirationDate;

  private String firstName;

  private String middleName;

  private String lastName;

  private String addressLine1;

  private String city;

  private String state;

  private String zipCode;

  private String dob;

  private String sex;

  private String eyeColor;

  private String height;

  private String weight;

  private String endorsements;

  private String restrictions;

  public DocumentDetails() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public DocumentDetails(String identifyingNumber, String issuer, String issuedDate, String expirationDate, String addressLine1, String city, String state, String zipCode, String dob) {
    this.identifyingNumber = identifyingNumber;
    this.issuer = issuer;
    this.issuedDate = issuedDate;
    this.expirationDate = expirationDate;
    this.addressLine1 = addressLine1;
    this.city = city;
    this.state = state;
    this.zipCode = zipCode;
    this.dob = dob;
  }

  public DocumentDetails identifyingNumber(String identifyingNumber) {
    this.identifyingNumber = identifyingNumber;
    return this;
  }

  /**
   * Unique identifier for each transaction request.
   * @return identifyingNumber
  */
  @NotNull @Size(max = 36)   @Schema(name = "identifyingNumber", example = "123456789", description = "Unique identifier for each transaction request.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("identifyingNumber")
  public String getIdentifyingNumber() {
    return identifyingNumber;
  }

  public void setIdentifyingNumber(String identifyingNumber) {
    this.identifyingNumber = identifyingNumber;
  }

  public DocumentDetails issuer(String issuer) {
    this.issuer = issuer;
    return this;
  }

  /**
   * State Code
   * @return issuer
  */
  @NotNull @Size(max = 2)   @Schema(name = "issuer", example = "GA", description = "State Code", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("issuer")
  public String getIssuer() {
    return issuer;
  }

  public void setIssuer(String issuer) {
    this.issuer = issuer;
  }

  public DocumentDetails issuedDate(String issuedDate) {
    this.issuedDate = issuedDate;
    return this;
  }

  /**
   * Issuer Date. MM/DD/YYYY
   * @return issuedDate
  */
  @NotNull @Size(max = 10)   @Schema(name = "issuedDate", example = "12/01/2016", description = "Issuer Date. MM/DD/YYYY", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("issuedDate")
  public String getIssuedDate() {
    return issuedDate;
  }

  public void setIssuedDate(String issuedDate) {
    this.issuedDate = issuedDate;
  }

  public DocumentDetails expirationDate(String expirationDate) {
    this.expirationDate = expirationDate;
    return this;
  }

  /**
   * Expiration Date. MM/DD/YYYY
   * @return expirationDate
  */
  @NotNull @Size(max = 10)   @Schema(name = "expirationDate", example = "12/01/2022", description = "Expiration Date. MM/DD/YYYY", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("expirationDate")
  public String getExpirationDate() {
    return expirationDate;
  }

  public void setExpirationDate(String expirationDate) {
    this.expirationDate = expirationDate;
  }

  public DocumentDetails firstName(String firstName) {
    this.firstName = firstName;
    return this;
  }

  /**
   * Driving license owner first name
   * @return firstName
  */
  @Size(max = 100)   @Schema(name = "firstName", example = "driverFirstName", description = "Driving license owner first name", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("firstName")
  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public DocumentDetails middleName(String middleName) {
    this.middleName = middleName;
    return this;
  }

  /**
   * Driving license owner last name
   * @return middleName
  */
  @Size(max = 100)   @Schema(name = "middleName", example = "driverMiddleName", description = "Driving license owner last name", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("middleName")
  public String getMiddleName() {
    return middleName;
  }

  public void setMiddleName(String middleName) {
    this.middleName = middleName;
  }

  public DocumentDetails lastName(String lastName) {
    this.lastName = lastName;
    return this;
  }

  /**
   * Driving license owner last name
   * @return lastName
  */
  @Size(max = 100)   @Schema(name = "lastName", example = "driverLastName", description = "Driving license owner last name", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("lastName")
  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public DocumentDetails addressLine1(String addressLine1) {
    this.addressLine1 = addressLine1;
    return this;
  }

  /**
   * Driving license owner address
   * @return addressLine1
  */
  @NotNull @Size(max = 100)   @Schema(name = "addressLine1", example = "123 Main St", description = "Driving license owner address", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("addressLine1")
  public String getAddressLine1() {
    return addressLine1;
  }

  public void setAddressLine1(String addressLine1) {
    this.addressLine1 = addressLine1;
  }

  public DocumentDetails city(String city) {
    this.city = city;
    return this;
  }

  /**
   * City
   * @return city
  */
  @NotNull @Size(max = 100)   @Schema(name = "city", example = "Atlanta", description = "City", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("city")
  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public DocumentDetails state(String state) {
    this.state = state;
    return this;
  }

  /**
   * State
   * @return state
  */
  @NotNull @Size(max = 2)   @Schema(name = "state", example = "GA", description = "State", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("state")
  public String getState() {
    return state;
  }

  public void setState(String state) {
    this.state = state;
  }

  public DocumentDetails zipCode(String zipCode) {
    this.zipCode = zipCode;
    return this;
  }

  /**
   * Zip code
   * @return zipCode
  */
  @NotNull @Size(max = 100)   @Schema(name = "zipCode", example = "30004", description = "Zip code", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("zipCode")
  public String getZipCode() {
    return zipCode;
  }

  public void setZipCode(String zipCode) {
    this.zipCode = zipCode;
  }

  public DocumentDetails dob(String dob) {
    this.dob = dob;
    return this;
  }

  /**
   * DOB. MM/DD/YYYY format.
   * @return dob
  */
  @NotNull @Size(max = 10)   @Schema(name = "dob", example = "1012000", description = "DOB. MM/DD/YYYY format.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("dob")
  public String getDob() {
    return dob;
  }

  public void setDob(String dob) {
    this.dob = dob;
  }

  public DocumentDetails sex(String sex) {
    this.sex = sex;
    return this;
  }

  /**
   * A person's gender
   * @return sex
  */
  @Size(max = 2)   @Schema(name = "sex", example = "F", description = "A person's gender", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("sex")
  public String getSex() {
    return sex;
  }

  public void setSex(String sex) {
    this.sex = sex;
  }

  public DocumentDetails eyeColor(String eyeColor) {
    this.eyeColor = eyeColor;
    return this;
  }

  /**
   * The eye color of the bearer
   * @return eyeColor
  */
  @Size(max = 10)   @Schema(name = "eyeColor", example = "BLUE", description = "The eye color of the bearer", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("eyeColor")
  public String getEyeColor() {
    return eyeColor;
  }

  public void setEyeColor(String eyeColor) {
    this.eyeColor = eyeColor;
  }

  public DocumentDetails height(String height) {
    this.height = height;
    return this;
  }

  /**
   * A measurement of a person's height
   * @return height
  */
  @Size(max = 10)   @Schema(name = "height", example = "5'7\\", description = "A measurement of a person's height", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("height")
  public String getHeight() {
    return height;
  }

  public void setHeight(String height) {
    this.height = height;
  }

  public DocumentDetails weight(String weight) {
    this.weight = weight;
    return this;
  }

  /**
   * A measurement of a person's weight.
   * @return weight
  */
  @Size(max = 10)   @Schema(name = "weight", example = "135", description = "A measurement of a person's weight.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("weight")
  public String getWeight() {
    return weight;
  }

  public void setWeight(String weight) {
    this.weight = weight;
  }

  public DocumentDetails endorsements(String endorsements) {
    this.endorsements = endorsements;
    return this;
  }

  /**
   * endorsements
   * @return endorsements
  */
    @Schema(name = "endorsements", example = "xx", description = "endorsements", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("endorsements")
  public String getEndorsements() {
    return endorsements;
  }

  public void setEndorsements(String endorsements) {
    this.endorsements = endorsements;
  }

  public DocumentDetails restrictions(String restrictions) {
    this.restrictions = restrictions;
    return this;
  }

  /**
   * restrictions
   * @return restrictions
  */
    @Schema(name = "restrictions", example = "xx", description = "restrictions", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("restrictions")
  public String getRestrictions() {
    return restrictions;
  }

  public void setRestrictions(String restrictions) {
    this.restrictions = restrictions;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocumentDetails documentDetails = (DocumentDetails) o;
    return Objects.equals(this.identifyingNumber, documentDetails.identifyingNumber) &&
        Objects.equals(this.issuer, documentDetails.issuer) &&
        Objects.equals(this.issuedDate, documentDetails.issuedDate) &&
        Objects.equals(this.expirationDate, documentDetails.expirationDate) &&
        Objects.equals(this.firstName, documentDetails.firstName) &&
        Objects.equals(this.middleName, documentDetails.middleName) &&
        Objects.equals(this.lastName, documentDetails.lastName) &&
        Objects.equals(this.addressLine1, documentDetails.addressLine1) &&
        Objects.equals(this.city, documentDetails.city) &&
        Objects.equals(this.state, documentDetails.state) &&
        Objects.equals(this.zipCode, documentDetails.zipCode) &&
        Objects.equals(this.dob, documentDetails.dob) &&
        Objects.equals(this.sex, documentDetails.sex) &&
        Objects.equals(this.eyeColor, documentDetails.eyeColor) &&
        Objects.equals(this.height, documentDetails.height) &&
        Objects.equals(this.weight, documentDetails.weight) &&
        Objects.equals(this.endorsements, documentDetails.endorsements) &&
        Objects.equals(this.restrictions, documentDetails.restrictions);
  }

  @Override
  public int hashCode() {
    return Objects.hash(identifyingNumber, issuer, issuedDate, expirationDate, firstName, middleName, lastName, addressLine1, city, state, zipCode, dob, sex, eyeColor, height, weight, endorsements, restrictions);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocumentDetails {\n");
    sb.append("    identifyingNumber: ").append(toIndentedString(identifyingNumber)).append("\n");
    sb.append("    issuer: ").append(toIndentedString(issuer)).append("\n");
    sb.append("    issuedDate: ").append(toIndentedString(issuedDate)).append("\n");
    sb.append("    expirationDate: ").append(toIndentedString(expirationDate)).append("\n");
    sb.append("    firstName: ").append(toIndentedString(firstName)).append("\n");
    sb.append("    middleName: ").append(toIndentedString(middleName)).append("\n");
    sb.append("    lastName: ").append(toIndentedString(lastName)).append("\n");
    sb.append("    addressLine1: ").append(toIndentedString(addressLine1)).append("\n");
    sb.append("    city: ").append(toIndentedString(city)).append("\n");
    sb.append("    state: ").append(toIndentedString(state)).append("\n");
    sb.append("    zipCode: ").append(toIndentedString(zipCode)).append("\n");
    sb.append("    dob: ").append(toIndentedString(dob)).append("\n");
    sb.append("    sex: ").append(toIndentedString(sex)).append("\n");
    sb.append("    eyeColor: ").append(toIndentedString(eyeColor)).append("\n");
    sb.append("    height: ").append(toIndentedString(height)).append("\n");
    sb.append("    weight: ").append(toIndentedString(weight)).append("\n");
    sb.append("    endorsements: ").append(toIndentedString(endorsements)).append("\n");
    sb.append("    restrictions: ").append(toIndentedString(restrictions)).append("\n");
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

