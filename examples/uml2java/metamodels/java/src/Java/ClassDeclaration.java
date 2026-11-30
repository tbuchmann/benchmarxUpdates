/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Class Declaration</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.ClassDeclaration#isIsAbstract <em>Is Abstract</em>}</li>
 *   <li>{@link Java.ClassDeclaration#isIsSealed <em>Is Sealed</em>}</li>
 *   <li>{@link Java.ClassDeclaration#getSuperclass <em>Superclass</em>}</li>
 *   <li>{@link Java.ClassDeclaration#getPermits <em>Permits</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getClassDeclaration()
 * @model
 * @generated
 */
public interface ClassDeclaration extends TypeDeclaration {
	/**
	 * Returns the value of the '<em><b>Is Abstract</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Abstract</em>' attribute.
	 * @see #setIsAbstract(boolean)
	 * @see Java.JavaPackage#getClassDeclaration_IsAbstract()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsAbstract();

	/**
	 * Sets the value of the '{@link Java.ClassDeclaration#isIsAbstract <em>Is Abstract</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Abstract</em>' attribute.
	 * @see #isIsAbstract()
	 * @generated
	 */
	void setIsAbstract(boolean value);

	/**
	 * Returns the value of the '<em><b>Is Sealed</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Sealed</em>' attribute.
	 * @see #setIsSealed(boolean)
	 * @see Java.JavaPackage#getClassDeclaration_IsSealed()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsSealed();

	/**
	 * Sets the value of the '{@link Java.ClassDeclaration#isIsSealed <em>Is Sealed</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Sealed</em>' attribute.
	 * @see #isIsSealed()
	 * @generated
	 */
	void setIsSealed(boolean value);

	/**
	 * Returns the value of the '<em><b>Superclass</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Superclass</em>' containment reference.
	 * @see #setSuperclass(ClassOrInterfaceType)
	 * @see Java.JavaPackage#getClassDeclaration_Superclass()
	 * @model containment="true"
	 * @generated
	 */
	ClassOrInterfaceType getSuperclass();

	/**
	 * Sets the value of the '{@link Java.ClassDeclaration#getSuperclass <em>Superclass</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Superclass</em>' containment reference.
	 * @see #getSuperclass()
	 * @generated
	 */
	void setSuperclass(ClassOrInterfaceType value);

	/**
	 * Returns the value of the '<em><b>Permits</b></em>' containment reference list.
	 * The list contents are of type {@link Java.ClassOrInterfaceType}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Permits</em>' containment reference list.
	 * @see Java.JavaPackage#getClassDeclaration_Permits()
	 * @model containment="true"
	 * @generated
	 */
	EList<ClassOrInterfaceType> getPermits();

} // ClassDeclaration
