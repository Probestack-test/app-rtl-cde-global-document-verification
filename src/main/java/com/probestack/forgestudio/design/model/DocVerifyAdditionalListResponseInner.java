package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocVerifyAdditionalListResponseInner
 */
@JsonTypeName("DocVerifyAdditionalListResponse_inner")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocVerifyAdditionalListResponseInner {

  private String imageId;

  private String userNote;

  public DocVerifyAdditionalListResponseInner imageId(String imageId) {
    this.imageId = imageId;
    return this;
  }

  /**
   * Get imageId
   * @return imageId
  */
    @Schema(name = "imageId", example = "33c8351f-59ea-45f2-88ed-471cf665a70c", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("imageId")
  public String getImageId() {
    return imageId;
  }

  public void setImageId(String imageId) {
    this.imageId = imageId;
  }

  public DocVerifyAdditionalListResponseInner userNote(String userNote) {
    this.userNote = userNote;
    return this;
  }

  /**
   * Get userNote
   * @return userNote
  */
    @Schema(name = "userNote", example = "Utility bill", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("userNote")
  public String getUserNote() {
    return userNote;
  }

  public void setUserNote(String userNote) {
    this.userNote = userNote;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocVerifyAdditionalListResponseInner docVerifyAdditionalListResponseInner = (DocVerifyAdditionalListResponseInner) o;
    return Objects.equals(this.imageId, docVerifyAdditionalListResponseInner.imageId) &&
        Objects.equals(this.userNote, docVerifyAdditionalListResponseInner.userNote);
  }

  @Override
  public int hashCode() {
    return Objects.hash(imageId, userNote);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocVerifyAdditionalListResponseInner {\n");
    sb.append("    imageId: ").append(toIndentedString(imageId)).append("\n");
    sb.append("    userNote: ").append(toIndentedString(userNote)).append("\n");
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

