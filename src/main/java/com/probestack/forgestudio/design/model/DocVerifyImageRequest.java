package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocVerifyImageRequest
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocVerifyImageRequest {

  private String tenantId;

  private String applicationId;

  private String consumerId;

  private String referenceTransactionId;

  /**
   * Type of image the request is trying to retrieve
   */
  public enum ImageTypeEnum {
    CROPPEDFACE("croppedFace"),
    
    FRONT("front"),
    
    BACK("back"),
    
    SELFIE("selfie"),
    
    ADDITIONALDOCS("additionalDocs");

    private String value;

    ImageTypeEnum(String value) {
      this.value = value;
    }

    /** Returns the value. */
    @JsonValue
    public String getValue() {
      return value;
    }

    /** To string. */
    @Override
    public String toString() {
      return String.valueOf(value);
    }

    /** From value. */
    @JsonCreator
    public static ImageTypeEnum fromValue(String value) {
      for (ImageTypeEnum b : ImageTypeEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }
  }
  private ImageTypeEnum imageType;

  private String imageOrder;

  private String imageID;

  public DocVerifyImageRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public DocVerifyImageRequest(String tenantId, String applicationId, String consumerId, String referenceTransactionId, ImageTypeEnum imageType) {
    this.tenantId = tenantId;
    this.applicationId = applicationId;
    this.consumerId = consumerId;
    this.referenceTransactionId = referenceTransactionId;
    this.imageType = imageType;
  }

  public DocVerifyImageRequest tenantId(String tenantId) {
    this.tenantId = tenantId;
    return this;
  }

  /**
   * The number used to identify the customer.
   * @return tenantId
  */
  @NotNull @Size(max = 16)   @Schema(name = "tenantId", example = "equfiaxTest", description = "The number used to identify the customer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("tenantId")
  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public DocVerifyImageRequest applicationId(String applicationId) {
    this.applicationId = applicationId;
    return this;
  }

  /**
   * Application Id used to identify the customer.
   * @return applicationId
  */
  @NotNull @Size(max = 80)   @Schema(name = "applicationId", example = "rome", description = "Application Id used to identify the customer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("applicationId")
  public String getApplicationId() {
    return applicationId;
  }

  public void setApplicationId(String applicationId) {
    this.applicationId = applicationId;
  }

  public DocVerifyImageRequest consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Unique id used to identify each idvidual customer. Like email address
   * @return consumerId
  */
  @NotNull @Size(max = 80)   @Schema(name = "consumerId", example = "3e14c589921981bcaeb03e29a97a1023", description = "Unique id used to identify each idvidual customer. Like email address", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public DocVerifyImageRequest referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * Unique id for each request
   * @return referenceTransactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "referenceTransactionId", example = "re555-899-aeb0373-54kgfgk", description = "Unique id for each request", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyImageRequest imageType(ImageTypeEnum imageType) {
    this.imageType = imageType;
    return this;
  }

  /**
   * Type of image the request is trying to retrieve
   * @return imageType
  */
  @NotNull   @Schema(name = "imageType", example = "front", description = "Type of image the request is trying to retrieve", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("imageType")
  public ImageTypeEnum getImageType() {
    return imageType;
  }

  public void setImageType(ImageTypeEnum imageType) {
    this.imageType = imageType;
  }

  public DocVerifyImageRequest imageOrder(String imageOrder) {
    this.imageOrder = imageOrder;
    return this;
  }

  /**
   * Multiple document number
   * @return imageOrder
  */
  @Size(max = 2)   @Schema(name = "imageOrder", example = "1", description = "Multiple document number", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("imageOrder")
  public String getImageOrder() {
    return imageOrder;
  }

  public void setImageOrder(String imageOrder) {
    this.imageOrder = imageOrder;
  }

  public DocVerifyImageRequest imageID(String imageID) {
    this.imageID = imageID;
    return this;
  }

  /**
   * Unique identifier of the additional document
   * @return imageID
  */
  @Size(max = 80)   @Schema(name = "imageID", example = "33c8351f-59ea-45f2-88ed-471cf665a70c", description = "Unique identifier of the additional document", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("imageID")
  public String getImageID() {
    return imageID;
  }

  public void setImageID(String imageID) {
    this.imageID = imageID;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocVerifyImageRequest docVerifyImageRequest = (DocVerifyImageRequest) o;
    return Objects.equals(this.tenantId, docVerifyImageRequest.tenantId) &&
        Objects.equals(this.applicationId, docVerifyImageRequest.applicationId) &&
        Objects.equals(this.consumerId, docVerifyImageRequest.consumerId) &&
        Objects.equals(this.referenceTransactionId, docVerifyImageRequest.referenceTransactionId) &&
        Objects.equals(this.imageType, docVerifyImageRequest.imageType) &&
        Objects.equals(this.imageOrder, docVerifyImageRequest.imageOrder) &&
        Objects.equals(this.imageID, docVerifyImageRequest.imageID);
  }

  @Override
  public int hashCode() {
    return Objects.hash(tenantId, applicationId, consumerId, referenceTransactionId, imageType, imageOrder, imageID);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocVerifyImageRequest {\n");
    sb.append("    tenantId: ").append(toIndentedString(tenantId)).append("\n");
    sb.append("    applicationId: ").append(toIndentedString(applicationId)).append("\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("    imageType: ").append(toIndentedString(imageType)).append("\n");
    sb.append("    imageOrder: ").append(toIndentedString(imageOrder)).append("\n");
    sb.append("    imageID: ").append(toIndentedString(imageID)).append("\n");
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

