/**
 */
package Java;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Body Declaration</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.BodyDeclaration#getVisibility <em>Visibility</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getBodyDeclaration()
 * @model abstract="true"
 * @generated
 */
public interface BodyDeclaration extends AnnotatedElement {
	/**
	 * Returns the value of the '<em><b>Visibility</b></em>' attribute.
	 * The default value is <code>"package"</code>.
	 * The literals are from the enumeration {@link Java.Visibility}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Visibility</em>' attribute.
	 * @see Java.Visibility
	 * @see #setVisibility(Visibility)
	 * @see Java.JavaPackage#getBodyDeclaration_Visibility()
	 * @model default="package"
	 * @generated
	 */
	Visibility getVisibility();

	/**
	 * Sets the value of the '{@link Java.BodyDeclaration#getVisibility <em>Visibility</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Visibility</em>' attribute.
	 * @see Java.Visibility
	 * @see #getVisibility()
	 * @generated
	 */
	void setVisibility(Visibility value);

} // BodyDeclaration
