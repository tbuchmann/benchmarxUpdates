/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Enum Declaration</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.EnumDeclaration#getConstants <em>Constants</em>}</li>
 *   <li>{@link Java.EnumDeclaration#getImplementsInterfaces <em>Implements Interfaces</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getEnumDeclaration()
 * @model
 * @generated
 */
public interface EnumDeclaration extends TypeDeclaration {
	/**
	 * Returns the value of the '<em><b>Constants</b></em>' containment reference list.
	 * The list contents are of type {@link Java.EnumConstantDeclaration}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Constants</em>' containment reference list.
	 * @see Java.JavaPackage#getEnumDeclaration_Constants()
	 * @model containment="true"
	 * @generated
	 */
	EList<EnumConstantDeclaration> getConstants();

	/**
	 * Returns the value of the '<em><b>Implements Interfaces</b></em>' containment reference list.
	 * The list contents are of type {@link Java.ClassOrInterfaceType}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Implements Interfaces</em>' containment reference list.
	 * @see Java.JavaPackage#getEnumDeclaration_ImplementsInterfaces()
	 * @model containment="true"
	 * @generated
	 */
	EList<ClassOrInterfaceType> getImplementsInterfaces();

} // EnumDeclaration
