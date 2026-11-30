/**
 */
package Java;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Local Class Declaration Statement</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.LocalClassDeclarationStatement#getDeclaration <em>Declaration</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getLocalClassDeclarationStatement()
 * @model
 * @generated
 */
public interface LocalClassDeclarationStatement extends Statement {
	/**
	 * Returns the value of the '<em><b>Declaration</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Declaration</em>' containment reference.
	 * @see #setDeclaration(TypeDeclaration)
	 * @see Java.JavaPackage#getLocalClassDeclarationStatement_Declaration()
	 * @model containment="true" required="true"
	 * @generated
	 */
	TypeDeclaration getDeclaration();

	/**
	 * Sets the value of the '{@link Java.LocalClassDeclarationStatement#getDeclaration <em>Declaration</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Declaration</em>' containment reference.
	 * @see #getDeclaration()
	 * @generated
	 */
	void setDeclaration(TypeDeclaration value);

} // LocalClassDeclarationStatement
