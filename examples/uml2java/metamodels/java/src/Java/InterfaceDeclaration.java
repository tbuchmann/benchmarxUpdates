/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Interface Declaration</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.InterfaceDeclaration#isIsAnnotation <em>Is Annotation</em>}</li>
 *   <li>{@link Java.InterfaceDeclaration#getExtendedInterfaces <em>Extended Interfaces</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getInterfaceDeclaration()
 * @model
 * @generated
 */
public interface InterfaceDeclaration extends TypeDeclaration {
	/**
	 * Returns the value of the '<em><b>Is Annotation</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Annotation</em>' attribute.
	 * @see #setIsAnnotation(boolean)
	 * @see Java.JavaPackage#getInterfaceDeclaration_IsAnnotation()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsAnnotation();

	/**
	 * Sets the value of the '{@link Java.InterfaceDeclaration#isIsAnnotation <em>Is Annotation</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Annotation</em>' attribute.
	 * @see #isIsAnnotation()
	 * @generated
	 */
	void setIsAnnotation(boolean value);

	/**
	 * Returns the value of the '<em><b>Extended Interfaces</b></em>' containment reference list.
	 * The list contents are of type {@link Java.ClassOrInterfaceType}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Extended Interfaces</em>' containment reference list.
	 * @see Java.JavaPackage#getInterfaceDeclaration_ExtendedInterfaces()
	 * @model containment="true"
	 * @generated
	 */
	EList<ClassOrInterfaceType> getExtendedInterfaces();

} // InterfaceDeclaration
