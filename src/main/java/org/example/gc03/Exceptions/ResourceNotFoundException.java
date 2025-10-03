package org.example.gc03.Exceptions;

/**
 * Exception thrown when a requested resource cannot be found or accessed.
 * This exception is typically used to indicate situations where:
 * <ul>
 *   <li>A file or configuration resource is missing from the expected location</li>
 *   <li>A required resource is not found or available</li>
 * </ul>
 */
public class ResourceNotFoundException extends Exception {

  /**
   * Constructs a new ResourceNotFoundException with the specified detail message.
   * The detail message should provide specific information about which
   * resource could not be found and where it was expected.
   *
   * @param message the detail message explaining which resource was not found.
   *                The detail message is saved for later retrieval by the
   *                {@link #getMessage()} method.
   */
  public ResourceNotFoundException(String message) {
    super(message);
  }
}